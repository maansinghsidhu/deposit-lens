# 개인정보 처리방침 — DepositLens

**발효일:** 2026년 12월 27일  
**개발자:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**주소:** 89 Queens Head Road, Birmingham, UK  
**온라인 URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#deposit-lens

## 1. 오프라인 우선 로컬 저장소
DepositLens는 강제 계정이나 회원가입 벽 없이 기본적으로 100% 오프라인으로 작동합니다. 점검 유닛, 방 체크리스트, 감가상각 계산, 서명 스트로크 및 스탬프가 찍힌 점검 사진은 기기 내 개인 앱 저장소(Room 데이터베이스, DataStore 환경 설정 및 로컬 파일)에 로컬로 저장됩니다.

## 2. 카메라 및 공유 사진 접근
DepositLens는 현장 점검 중 방 사진을 촬영하기로 선택한 경우에만 `android.permission.CAMERA`를 요청하며, Android 공유 시트를 통해 명시적으로 선택하거나 공유한 이미지에 접근하여 SHA-256 증거 해시를 계산하고 가시적 날짜/시간 워터마크를 적용합니다.

## 3. 선택적 Pro 클라우드 동기화 및 Firebase AI Logic
- **선택적 Google 로그인 및 클라우드 Firestore 동기화**: 설정에서 Google Credential Manager를 통해 로그인하도록 선택하면 레코드는 인증된 사용자 경로와 `deposit-lens`라는 이름의 Firestore 데이터베이스로 격리됩니다.
- **Firebase AI Logic (`gemini-2.5-flash`)**: 온라인 상태에서 Pro 플랜의 **중립적 델타 초안 작성 (AI)**을 명시적으로 탭하면 선택한 방 쌍의 메타데이터와 사진이 중립적인 상태 요약을 생성하기 위해서만 Firebase AI Logic으로 전송됩니다. 타사 광고에 데이터가 사용되지 않습니다.

## 4. Google Play Billing
구독 및 일회성 Pro 잠금 해제는 Google Play Billing에서 직접 처리합니다. Northfield Software LTD는 결제 카드 세부 정보를 받거나 저장하지 않습니다.

## 5. 데이터 삭제 및 연락처
언제든지 기기에서 유닛을 로컬로 삭제하거나, 설정에서 로그아웃하거나, `maanindersinghsidhu@gmail.com`으로 연락하여 클라우드 레코드 삭제를 요청할 수 있습니다.
