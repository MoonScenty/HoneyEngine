# Honey Engine

[Productive Bees](https://github.com/JDKDigital/productive-bees)용 NeoForge 애드온 모드입니다.
꿀(Honey)을 소모해 FE를 생산하고, **Productive Bees의 기계 4종에만** FE를 전달하는 블록 **Honey Engine**을 추가합니다.

> 🚧 개발 초기 단계입니다. 아래 기능은 목표이며 아직 구현되지 않았습니다.

## 목표 기능

- 꿀을 연료로 소모해 FE 생산
- 아래 4종의 기계에만 FE 전달
- 그 외의 기계, 케이블, 배터리 등에는 FE를 전달하지 않음

### FE 전달 대상

| 기계 | 블록 ID |
| --- | --- |
| Powered Centrifuge | `productivebees:powered_centrifuge` |
| Heated Centrifuge | `productivebees:heated_centrifuge` |
| Incubator | `productivebees:incubator` |
| Breeding Chamber | `productivebees:breeding_chamber` |

### Honey Generator와의 차이

Productive Bees의 Honey Generator는 인접한 모든 FE 수용 블록에 에너지를 공급하는 범용 발전기입니다.
Honey Engine은 위 4종만을 위한 전용 동력원입니다.

## 개발 환경

| 항목 | 버전 |
| --- | --- |
| Minecraft | 1.21.1 |
| NeoForge | 21.1.268 |
| Java | 21 |

## 빌드 및 실행

Windows에서는 `./gradlew` 대신 `.\gradlew.bat`을 사용하세요.

```sh
./gradlew build      # 빌드 (결과물: build/libs/)
./gradlew runClient  # 개발용 클라이언트 실행
```

## 라이선스

All Rights Reserved
