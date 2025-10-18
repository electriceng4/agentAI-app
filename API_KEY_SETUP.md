# 🔐 API 키 설정 가이드

## 📋 개요
이 프로젝트에서는 API 키를 안전하게 관리하기 위해 환경변수를 사용합니다.

## 🚀 설정 방법

### 1. OpenAI API 키 설정

1. **OpenAI 웹사이트에서 API 키 발급**:
   - [OpenAI Platform](https://platform.openai.com/api-keys) 접속
   - 계정 로그인 후 "Create new secret key" 클릭
   - API 키 복사

2. **local.properties 파일 수정**:
   ```properties
   # API Keys (for development only)
   # Replace with your actual OpenAI API key
   OPENAI_API_KEY=sk-proj-your-actual-api-key-here
   ```

3. **Android Studio에서 프로젝트 동기화**:
   - **File → Sync Project with Gradle Files**
   - 또는 **Gradle sync** 버튼 클릭

### 2. Google API 키 설정 (선택사항)

1. **Google Cloud Console에서 API 키 발급**:
   - [Google Cloud Console](https://console.cloud.google.com/) 접속
   - 프로젝트 생성 후 API 키 발급

2. **local.properties 파일에 추가**:
   ```properties
   GOOGLE_WEB_CLIENT_ID=your-google-web-client-id-here
   ```

## 🔒 보안 주의사항

### ✅ 안전한 것들
- `local.properties` 파일은 `.gitignore`에 포함되어 Git에 커밋되지 않음
- API 키는 `BuildConfig`를 통해 앱에서만 접근 가능
- 로그에는 마스킹된 API 키만 표시됨

### ⚠️ 주의사항
- **절대** API 키를 코드에 하드코딩하지 마세요
- `local.properties` 파일을 다른 사람과 공유하지 마세요
- API 키가 노출된 경우 즉시 재발급하세요

## 🛠️ 개발자 모드에서 API 키 확인

앱의 **설정 → 개발자 모드**에서 API 키 설정 상태를 확인할 수 있습니다:

- ✅ **정상**: API 키가 올바르게 설정됨
- ❌ **오류**: API 키가 설정되지 않음 또는 잘못됨

## 🔧 문제 해결

### API 키가 인식되지 않는 경우
1. `local.properties` 파일의 경로 확인
2. Gradle 동기화 재실행
3. 앱 재빌드

### API 호출 실패 시
1. API 키 유효성 확인
2. OpenAI 계정 크레딧 확인
3. 네트워크 연결 상태 확인

## 📞 지원

문제가 지속되면 개발팀에 문의하세요.
