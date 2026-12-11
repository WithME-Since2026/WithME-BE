# 배포 가이드

## 구성

- CI: PR(`main`, `develop`) 시 빌드 + 테스트 (H2 인메모리)
- CD: `develop` push 또는 수동 실행 시 GHCR 이미지 빌드 → EC2 배포
- 배포 방식: Blue-Green 무중단. nginx(8080)가 `withme-app-blue` / `withme-app-green` 중
  한쪽만 바라보고, 새 색이 healthy 가 된 뒤 upstream 을 전환한다. 자세한 내용은 [BLUE_GREEN.md](./BLUE_GREEN.md)
- 배포 검증: `/actuator/health` 기반 컨테이너 healthcheck. 실패하면 전환하지 않으므로 라이브는 무손상

## GitHub 설정

### Secrets

| 이름 | 설명                                                       |
|---|----------------------------------------------------------|
| `EC2_HOST` | EC2 퍼블릭 IP 또는 도메인                                        |
| `EC2_USER` | `ubuntu` 또는 `ec2-user`                                   |
| `EC2_SSH_KEY` | `.pem` 파일 전체 내용                                          |
| `DB_URL` | **완전한 JDBC URL** (`jdbc:postgresql://<host>:5432/withme`) |
| `DB_USERNAME` | DB 계정                                                    |
| `DB_PASSWORD` | DB 비밀번호                                                  |
| `JWT_SECRET` | JWT 서명 키                                                 |
| `MAIL_USERNAME` | 인증코드 발송 계정 (Gmail 주소)                                  |
| `MAIL_PASSWORD` | 해당 계정의 앱 비밀번호. 일반 로그인 비밀번호로는 SMTP 인증이 안 된다.        |
| `KAKAO_CLIENT_ID` | 카카오 앱 REST API 키                                          |
| `KAKAO_CLIENT_SECRET` | 카카오 앱 Client Secret                                      |
| `KAKAO_REDIRECT_URI` | 카카오 로그인 Redirect URI. 카카오 개발자 콘솔에 등록한 값과 정확히 같아야 한다.      |
| `KAKAO_ADMIN_KEY` | (선택) 카카오 앱 Admin 키. 미등록이면 회원 탈퇴 시 카카오 연결 끊기(unlink)만 건너뛴다. |
| `AWS_S3_BUCKET` | (선택) 프로필 이미지 버킷 이름. 미등록이면 기동은 정상이고 이미지 업로드만 실패한다. |
| `AWS_REGION` | (선택) 버킷 리전. 미등록이면 `ap-northeast-2`. 버킷 리전과 같아야 이미지 URL 이 맞는다. |
| `DISCORD_WEBHOOK_URL` | (선택) 5xx 알림용 Discord 웹훅 URL. 미등록이면 알림만 꺼지고 배포는 정상 진행. |
| `DISCORD_WEBHOOK_ENABLED` | (선택) 미등록이면 `true`. 웹훅 URL 은 두고 알림만 끄고 싶을 때 `false` 로 등록. |
| `HOLIDAY_API_KEY` | (선택) 공공데이터포털 특일 정보 인증키(Encoding 키). 미등록이면 공휴일 동기화만 건너뛰고 기동은 정상. |
| `HOLIDAY_SYNC_ENABLED` | (선택) 미등록이면 `true`. 키는 두고 동기화만 끄고 싶을 때 `false` 로 등록. |

`GITHUB_TOKEN` 은 자동 제공되므로 등록하지 않는다.

### Variables

| 이름 | 기본값 | 용도 |
|---|---|---|
| `DDL_AUTO` | `validate` | 바꾸지 않는다. 스키마는 Flyway 만 변경한다 |
| `FLYWAY_ENABLED` | `true` | 바꾸지 않는다 |

## DB 마이그레이션

스키마는 Flyway 가 관리한다. `V1__baseline_schema.sql` 이 현재 엔티티 기준 전체 스키마이고,
모든 문장이 "이미 있으면 건너뛰기"라 **빈 DB 와 `ddl-auto` 로 만들어진 기존 DB 양쪽에서 그대로 돈다.**
빈 DB 도 별도 절차 없이 배포하면 된다.

> 이전 `V1`~`V16` 은 Boot 4 에서 Flyway 자동 실행 모듈(`spring-boot-starter-flyway`)이 빠져 있어
> 한 번도 실행되지 않았고, 실제 스키마(camelCase 컬럼 등)와도 맞지 않아 `V1` 하나로 통합했다.

`baseline-on-migrate: true` + `baseline-version: 0` 이라 이력 테이블이 없는 기존 DB 는
버전 0 으로 baseline 된 뒤 `V1` 부터 적용된다.

### 기존 DB 에 처음 적용할 때 — 배포 전 점검

**1. 예전 이력 테이블이 있으면 지운다**

```bash
psql -h <DB호스트> -U <user> -d withme -c "SELECT to_regclass('flyway_schema_history');"
```

결과가 비어 있지 않으면 삭제된 예전 파일 기준 이력이라 검증 단계에서 기동이 막힌다.
`V1` 은 다시 돌아도 안전하므로 이력만 지운다:

```bash
psql -h <DB호스트> -U <user> -d withme -c 'DROP TABLE flyway_schema_history;'
```

**2. 새로 걸리는 제약을 어기는 데이터가 없는지 확인한다**

`V1` 은 JPA 로 표현할 수 없던 유니크 인덱스·CHECK 제약을 새로 건다. 위반 행이 있으면 그 문장에서 기동이 실패한다.
아래 쿼리가 모두 0 행이어야 한다:

```sql
-- 사용자/provider 당 ACTIVE 토큰 중복
SELECT "user_id", "provider" FROM "user_token" WHERE "status" = 'ACTIVE' GROUP BY 1, 2 HAVING count(*) > 1;
-- LOCAL 아이디 중복
SELECT "login_id" FROM "user_auth" WHERE "provider" = 'LOCAL' GROUP BY 1 HAVING count(*) > 1;
-- 같은 소셜 계정 중복
SELECT "provider", "providerUserId" FROM "user_auth" WHERE "providerUserId" IS NOT NULL GROUP BY 1, 2 HAVING count(*) > 1;
-- 삭제되지 않은 카테고리 이름 중복
SELECT "user_id", "category_name" FROM "categories" WHERE "deleted_at" IS NULL GROUP BY 1, 2 HAVING count(*) > 1;
-- 일정 날짜/시간 불일치
SELECT "schedule_id" FROM "schedules"
WHERE "end_date" < "start_date"
   OR ("all_day" AND ("start_time" IS NOT NULL OR "end_time" IS NOT NULL))
   OR (NOT "all_day" AND ("start_time" IS NULL OR "end_time" IS NULL));
```

**3. `categories` 를 백업한다**

`V1` 은 정렬 제약을 걸기 전에 사용자별 `sort_order` 를 `0..n-1` 로 다시 매긴다.
순서는 보존되지만 값이 바뀔 수 있다.

### 적용 확인

```bash
psql -h <DB호스트> -U <user> -d withme -c 'SELECT version, description, success FROM flyway_schema_history ORDER BY installed_rank;'
psql -h <DB호스트> -U <user> -d withme -c "SELECT conname, condeferrable, condeferred FROM pg_constraint WHERE conname = 'uk_category_user_sort_order';"
psql -h <DB호스트> -U <user> -d withme -c "SELECT conname, confdeltype FROM pg_constraint WHERE conname = 'fk_recurrence_exceptions_recurrence';"
```

- `uk_category_user_sort_order` 는 `condeferrable`/`condeferred` 가 모두 `t` 여야 한다.
  재정렬 중에는 `sort_order` 가 일시적으로 겹치므로 즉시 검사하면 정상 재정렬이 실패한다.
- `fk_recurrence_exceptions_recurrence` 는 `confdeltype` 이 `c`(연쇄 삭제)여야 한다.
  반복 규칙을 지우는 코드가 예외 회차의 연쇄 삭제에 기댄다.

### 이후 스키마 변경

`db/migration` 에 `V3__*.sql`, `V4__*.sql` 을 추가한다. 이미 배포된 파일은 고치지 않는다.
운영에서 `DDL_AUTO=update` 를 켜면 Flyway 이력과 실제 스키마가 어긋난다.

## EC2 사전 준비

```bash
sudo apt update && sudo apt install -y docker.io docker-compose-v2
sudo usermod -aG docker $USER   # 재로그인 필요
mkdir -p ~/withme
```

보안그룹: 8080 인바운드 오픈(nginx). DB 인스턴스는 EC2 사설 IP 에서만 5432 허용.

인스턴스 타입은 **최소 2GB(`t3.small`)** 여야 한다.
Blue-Green 은 전환 구간에 JVM 두 개가 동시에 떠 있으므로 `t3.micro`(1GB)에서는 성립하지 않는다.
(`docker-compose.yml` 의 `mem_limit: 700m` 이 각 앱의 상한이다.)

## S3 사전 준비 (프로필 이미지)

업로드는 서버가 하고, 프론트는 공개 URL 로 이미지를 읽는다.

**버킷**

- 이름에 점(`.`)을 넣지 않는다. HTTPS 인증서 오류가 난다.
- ACL 비활성화, 버전 관리 비활성화, 기본 암호화는 SSE-S3 (SSE-KMS 는 공개 URL 로 읽을 수 없다).
- 퍼블릭 액세스 차단은 ACL 항목 2개만 켜고 버킷 정책 항목 2개는 끈다.
- 버킷 정책으로 `profile/` 경로의 읽기만 공개한다.

```json
{
  "Version": "2012-10-17",
  "Statement": [{
    "Sid": "PublicReadProfileImages",
    "Effect": "Allow",
    "Principal": "*",
    "Action": "s3:GetObject",
    "Resource": "arn:aws:s3:::<버킷이름>/profile/*"
  }]
}
```

**EC2 권한**

액세스 키 대신 인스턴스에 IAM 역할을 연결한다. 앱은 AWS SDK 기본 체인으로 자격 증명을 찾는다.

```json
{
  "Version": "2012-10-17",
  "Statement": [{
    "Effect": "Allow",
    "Action": ["s3:PutObject", "s3:DeleteObject"],
    "Resource": "arn:aws:s3:::<버킷이름>/profile/*"
  }]
}
```

앱이 컨테이너 안에서 돌기 때문에 메타데이터 hop limit 이 1 이면 역할 자격 증명을 받지 못할 수 있다.

```bash
aws ec2 modify-instance-metadata-options --instance-id <인스턴스ID> --http-put-response-hop-limit 2
```

**업로드 용량**

앱 상한은 파일 5MB, 요청 6MB 이고 nginx 상한은 `nginx/upload-limit.conf` 의 6MB 다.
값을 바꾸면 `application.yml` 과 이 파일을 함께 바꾼다.

## 롤백

Blue-Green 이므로 직전 버전 컨테이너가 반대 색으로 그대로 살아 있다.
전환은 nginx upstream 한 줄이라 1초 미만이다.

```bash
cd ~/withme
./scripts/switch.sh          # 현재 라이브 색 확인
./scripts/switch.sh blue     # 직전 색으로 되돌리기 (또는 green)
```

배포 **중** 검증에 실패한 경우에는 되돌릴 것이 없다.
새 색이 healthy 가 된 뒤에야 트래픽이 넘어가므로 라이브는 한 번도 중단되지 않는다.
`deploy.sh` 는 실패한 대기 색만 정지시킨다.

특정 커밋으로 되돌리려면 `.env` 의 대기 색 변수(`APP_IMAGE_BLUE` 또는 `APP_IMAGE_GREEN`)를
해당 SHA 로 바꾼 뒤 그 색을 띄우고 전환한다:

```bash
docker compose pull app-green && docker compose up -d app-green
./scripts/switch.sh green
```

## 로컬 실행

```bash
# dev (기본 프로필)
DB_URL=jdbc:postgresql://localhost:5432/withme \
DB_USERNAME=postgres DB_PASSWORD=postgres \
JWT_SECRET=local-dev-secret \
./gradlew bootRun
```

배포된 DB 가 사설망에만 열려 있다면 SSH 터널을 사용한다:

```bash
ssh -i key.pem -L 5432:<DB사설IP>:5432 ubuntu@<EC2퍼블릭IP>
```
