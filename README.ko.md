# Payment Error Guide

[English](README.md) | **한국어**

결제 고객지원팀이 쓰는 내부 도구입니다. 오류 로그를 붙여 넣으면 예상 원인, 조치 방법, 고객 안내 문구를 정리합니다.

PayLane과 오류코드, 해결 사례는 이 프로젝트를 위해 만든 가상의 자료입니다.

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/images/report-dark.png">
  <img src="docs/images/report.png" alt="PAY-2001 진단 결과. 왼쪽에 조치 방법, 오른쪽에 복사할 수 있는 고객 안내 문구">
</picture>

*AI 없이 등록된 가이드로 작성한 결과입니다.*

## 하는 일

- 로그에서 오류코드를 찾습니다. 직접 고를 수도 있습니다.
- 오류코드 설명, 담당자가 확인한 최근 해결 사례 3건, 로그를 바탕으로 리포트를 작성합니다.
- AI 없이도 동작합니다. 키가 없거나 한도를 넘었거나 호출에 실패하면 등록된 가이드로 작성하고 그 사실을 표시합니다.
- 진단 기록을 남기고, 관리자는 오류코드와 해결 사례를 관리합니다.

## 설계에서 중요하게 본 것

**로그는 저장하거나 보내기 전에 가립니다.** 카드번호, 전화번호, 이메일, 주민등록번호, 비밀값을 먼저 바꿔 DB와 AI 서비스 어느 쪽에도 원래 값이 가지 않게 했습니다. 카드번호는 Luhn 검사로 확인해 긴 주문번호는 그대로 남깁니다.

**AI 출력을 그대로 믿지 않습니다.** 정해진 JSON 형식으로만 답을 받고, 로그에 없는 인용문은 버립니다. 화면에는 모두 이스케이프해 표시하며, CSP로 인라인 스크립트를 막습니다.

**실패한 AI 호출이 정상 답변처럼 보이지 않습니다.** 실패는 예외로 처리하고, 리포트에 등록된 가이드로 작성했다고 표시합니다.

**사람이 확인한 내용만 다음 진단에 씁니다.** AI 리포트를 해결 사례로 바로 저장하지 않습니다. 관리자가 확인한 해결 방법을 직접 적어야 다음 리포트에서 참고합니다.

**AI를 호출하는 동안 DB 트랜잭션을 잡지 않습니다.** 응답이 오래 걸릴 때 커넥션이 묶여 부족해지는 일을 막습니다.

**테스트와 실행 환경의 DB가 같습니다.** Testcontainers와 Flyway로 둘 다 PostgreSQL에서 돌립니다.

## 실행

Java 21과 Docker가 필요합니다.

```sh
./gradlew bootRun
```

http://localhost:8080 을 열고 `agent`나 `admin`으로 로그인합니다. PostgreSQL은 자동으로 시작됩니다. 비밀번호는 실행할 때마다 새로 만들어 로그에 출력합니다.

| 환경 변수 | 용도 |
|---|---|
| `AGENT_PASSWORD`, `ADMIN_PASSWORD` | 비밀번호 직접 지정 |
| `GEMINI_API_KEY` | AI 리포트 켜기 |
| `GEMINI_MODEL` | 모델 변경(기본값 `gemini-3.8-flash`) |

이 로그로 시험해 볼 수 있습니다.

```text
2026-12-14 10:21:07 ERROR PAY-2001 signature mismatch orderId=A-1024
2026-12-14 10:21:07 INFO  customerName=Kim phone=010-1234-5678
```

![오류 로그를 붙여 넣은 진단 화면](docs/images/diagnose.png)

## 테스트

```sh
./gradlew test
```

개인정보 가리기, AI 요청과 실패 처리, 권한, CSRF, HTML 이스케이프, 주요 흐름을 확인합니다. AI는 가짜 서버로 대신하므로 키가 필요 없습니다.

## 한계

- 알려진 형식만 가리므로 특이한 형식의 값은 놓칠 수 있습니다.
- 계정 두 개를 메모리에 둡니다. 실제로 운영한다면 회사 로그인과 연결해야 합니다.
- 진단 횟수 제한은 아직 없습니다.

## 기술

Java 21, Spring Boot 4.1, Spring Security, Spring Data JPA, Thymeleaf, PostgreSQL, Flyway, Testcontainers, Gemini API
