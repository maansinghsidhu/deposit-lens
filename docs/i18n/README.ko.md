# DepositLens — 입주 vs 퇴거 점검 및 보증금 정산 원장

**DepositLens** (`com.northfield.depositlens`)는 Kotlin, Jetpack Compose, Material 3, Room, DataStore 및 Jetpack Glance로 구축된 오프라인 우선 Android 부동산 점검 및 보증금 회계 앱입니다.

## 주요 기능
- **나란히 비교하는 차이 타임라인 & 하단 시트 방 검사기**: 유닛별로 방을 정리하고 입주 기준선과 퇴거 감사 상태(`변경 없음`, `자연 마모`, `세입자 과실 파손`, `분실`)를 비교합니다.
- **대화형 분할 커튼 & 고스트 오버레이 캔버스**: 쌍을 이룬 방 사진을 수평으로 드래그하고 벽과 가전제품의 정확한 정렬을 위해 고스트 오버레이 불투명도를 조정합니다.
- **정상 마모 감가상각 엔진**: 내부 페인트(3년), 카펫 및 패드(5년), 비품(7년), 가전제품(10년) 및 비례 배분되지 않는 청소/열쇠 비용에 대한 내용 연수 일할 계산 자동화.
- **불변 증거 스탬프**: SHA-256 사진 다이제스트를 계산하고 가져오거나 촬영한 사진에 EXIF/가시적 날짜/시간 워터마크를 포함합니다.
- **듀얼 임대인 & 세입자 서명패드 + 내보내기**: 무료 오프라인 CSV(수식 주입 안전) 및 텍스트 요약 내보내기, Pro 법원용 PDF 보고서, Firebase AI Logic(`gemini-2.5-flash`) 중립적 델타 초안 작성, 선택적 멀티 디바이스 테넌트 범위 Firestore 동기화.
- **네이티브 Android 통합**: Android 공유 시트 / 열기 이미지 수신기, 활성 교체 유닛용 동적 앱 바로 가기 및 Jetpack Glance 홈 화면 위젯.

## 개발 및 지원
- **회사**: Northfield Software LTD (89 Queens Head Road, Birmingham, UK)
- **지원**: `maanindersinghsidhu@gmail.com`
- **개인정보 처리방침**: [PRIVACY_POLICY.ko.md](PRIVACY_POLICY.ko.md)
