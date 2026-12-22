# Honey Engine

[Productive Bees](https://github.com/JDKDigital/productive-bees)용 NeoForge 애드온 모드입니다.
꿀(Honey)을 소모해 FE를 생산하고, **Productive Bees의 기계 4종에만** FE를 전달하는 블록 **Honey Engine**을 추가합니다.

## 기능

- 꿀을 연료로 소모해 FE 생산
- 아래 4종의 기계에만 FE 전달
- 그 외의 기계, 케이블, 배터리 등에는 FE를 전달하지 않으며, 외부에서 FE를 빼갈 수도 없음
- 꿀 양동이, 꿀이 든 병, 꿀 블록 또는 파이프로 꿀 공급

### FE 전달 대상

| 기계 | 블록 ID |
| --- | --- |
| Powered Centrifuge | `productivebees:powered_centrifuge` |
| Heated Centrifuge | `productivebees:heated_centrifuge` |
| Incubator | `productivebees:incubator` |
| Breeding Chamber | `productivebees:breeding_chamber` |

### Honey Generator와의 비교

| | Honey Generator | Honey Engine |
| --- | --- | --- |
| 발전 효율, 업그레이드, GUI | 기준 | 동일 |
| FE 전달 대상 | 인접한 모든 FE 수용 블록 | 위 4종만 |
| 케이블로 FE 추출 | 가능 | 불가능 |

### 설정

별도의 설정 파일은 없습니다. Productive Bees 서버 설정의 아래 값을 그대로 따릅니다.

| 설정 | 기본값 | 설명 |
| --- | --- | --- |
| `generatorPowerGen` | 60 | 틱당 FE 생산량 |
| `generatorHoneyUse` | 2 | 틱당 꿀 소모량(mB) |

업그레이드 효과도 Productive Bees의 업그레이드 설정을 따릅니다.

### 조합법

| | | |
| :---: | :---: | :---: |
| 구리 주괴 | 꿀 양동이 | 구리 주괴 |
| 구리 주괴 | 화로 | 구리 주괴 |
| 구리 주괴 | 구리 주괴 | 구리 주괴 |

## 개발 환경

| 항목 | 버전 |
| --- | --- |
| Minecraft | 1.21.1 |
| NeoForge | 21.1.268 |
| Productive Bees | 1.21.1-13.14.0 이상 |
| Java | 21 |

## 빌드 및 실행

Windows에서는 `./gradlew` 대신 `.\gradlew.bat`을 사용하세요.

```sh
./gradlew build      # 빌드 (결과물: build/libs/)
./gradlew runClient  # 개발용 클라이언트 실행
./gradlew runGameTestServer  # 게임 테스트 실행
```

## 라이선스

[MIT](LICENSE)
