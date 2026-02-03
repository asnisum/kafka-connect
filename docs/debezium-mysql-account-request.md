# MySQL DB 계정 생성 요청

## 사용 목적
Debezium CDC (Change Data Capture)를 통한 실시간 데이터 동기화
- MySQL binlog 기반 변경 데이터 캡처
- Kafka Connect를 통해 MSK로 데이터 스트리밍
- Elasticsearch로 실시간 데이터 색인

## 사용 기간
상시 (서비스 운영 기간)

---

## 기본 정보

| 항목 | 값 |
|------|-----|
| **접속 Cluster Endpoint** | develdb.db.devel.corp.musinsa.com:3306 |
| **계정 접근 논리 DB** | bizest (1개) |
| **Application Service 용도** | Kafka Connect (Debezium) CDC 연동 |
| **요청 DB 계정명** | debezium_cdc (검토 후 변경 가능) |

---

## 필요 권한

Debezium CDC 동작을 위해 아래 권한이 필요합니다.

```sql
-- Replication 권한 (binlog 읽기 필수)
GRANT REPLICATION SLAVE, REPLICATION CLIENT ON *.* TO 'debezium_cdc'@'%';

-- 대상 데이터베이스 SELECT 권한
GRANT SELECT ON bizest.* TO 'debezium_cdc'@'%';

-- 스키마 스냅샷을 위한 LOCK TABLES 권한
GRANT LOCK TABLES ON bizest.* TO 'debezium_cdc'@'%';

-- 테이블 메타데이터 조회 권한
GRANT SHOW DATABASES ON *.* TO 'debezium_cdc'@'%';
```

| 권한 | 용도 |
|------|------|
| `REPLICATION SLAVE` | binlog 이벤트 읽기 |
| `REPLICATION CLIENT` | binlog 위치 조회 (SHOW MASTER STATUS) |
| `SELECT` | 초기 스냅샷 및 테이블 데이터 조회 |
| `LOCK TABLES` | 스냅샷 시 테이블 일관성 보장 |
| `SHOW DATABASES` | 데이터베이스 메타데이터 조회 |

---

## MySQL 서버 설정 확인 요청

Debezium 정상 동작을 위해 아래 설정 확인 부탁드립니다.

```sql
SHOW VARIABLES LIKE 'log_bin';           -- ON 이어야 함
SHOW VARIABLES LIKE 'binlog_format';     -- ROW 이어야 함
SHOW VARIABLES LIKE 'binlog_row_image';  -- FULL 이어야 함
SHOW VARIABLES LIKE 'server_id';         -- 0이 아닌 값이어야 함
```

---

## 비고
- CDC 대상 테이블: (추후 공유 예정)
- 접속 IP 대역: (EKS NAT Gateway IP 확인 후 공유 예정)
