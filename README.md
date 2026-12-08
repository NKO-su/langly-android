# Ourilang Mobile

## Overview
Ourilang là ứng dụng Android hỗ trợ học ngoại ngữ thông qua nội dung đọc thực tế, hiện sử dụng bài báo từ The Guardian. Ứng dụng kết nối với Ourilang Backend để xác thực người dùng và tải nội dung bài báo.

## Features

-   Đăng ký tài khoản bằng email và mật khẩu
-   Kiểm tra định dạng email và độ dài mật khẩu ở phía ứng dụng
-   Đăng nhập bằng email và mật khẩu
-   Đăng nhập Google thông qua AndroidX Browser Custom Tabs và deep link `ourilang://auth`
-   Gửi lại email xác nhận đăng ký (`AuthApi` đã khai báo endpoint; giao diện hiện chưa có nút gọi)
-   Lưu Access Token và Refresh Token trên thiết bị
-   Tự động làm mới Access Token khi request gặp lỗi xác thực và thử lại request
-   Đăng xuất
-   Lấy danh sách bài báo theo từng trang
-   Xem chi tiết bài báo
-   Hiển thị thông báo khi không tải được bài báo hoặc bài báo không còn tồn tại
-   Hiển thị nhận diện "Powered by The Guardian"
-   Chuyển đổi giữa ba khu vực Đọc, Từ đã lưu và Ôn tập trên thanh điều hướng dưới; mỗi khu vực có back stack riêng (Navigation 3)
-   Chạm vào từ hoặc nhấn giữ và kéo để chọn một từ/cụm từ trong nội dung bài báo
-   Tra cứu từ tiếng Anh bằng dữ liệu từ điển SQLite được đóng gói trong ứng dụng
-   Hỗ trợ tra cứu một số dạng biến đổi của từ và tìm từ gốc
-   Dịch cụm từ tiếng Anh sang tiếng Việt bằng Google ML Kit Translation
-   Nhập từ hoặc cụm từ thủ công để tra cứu/dịch
-   Lưu từ vựng cùng nghĩa và ghi chú trên thiết bị
-   Tìm kiếm, xem chi tiết, chỉnh sửa ghi chú và xóa từ đã lưu
-   Chọn nhiều từ để xóa cùng lúc, có thanh hoàn tác trong 4 giây
-   Hiển thị số lần một từ đã được lưu
-   Vuốt thẻ tra cứu sang phải để lưu từ, sang trái để đóng
-   Đánh dấu những từ đã lưu khi chúng xuất hiện trong nội dung bài báo
-   Tự cài lại từ điển từ assets khi phiên bản từ điển (`DICT_VERSION`) tăng
-   Tạo nhóm ôn tập trong tab Ôn tập; tên nhóm không được rỗng và không được trùng (bỏ dấu cách hai đầu, không phân biệt hoa thường)
-   Hiển thị danh sách nhóm ôn tập, nhóm mới tạo nằm trên cùng, có trạng thái đang tải và trạng thái chưa có nhóm
-   Mở một nhóm ôn tập để xem các từ trong nhóm (hiện chưa có chức năng thêm từ)
-   Nâng cấp cơ sở dữ liệu Room từ version 1 lên 3 bằng migration, giữ nguyên từ đã lưu

## Tech Stack

-   Kotlin
-   Android
-   Jetpack Compose
-   Material 3
-   AndroidX Lifecycle / ViewModel
-   Kotlin Coroutines
-   Kotlin Flow / StateFlow
-   Retrofit
-   Gson Converter
-   OkHttp
-   OkHttp Logging Interceptor
-   DataStore Preferences
-   AndroidX Browser
-   Room
-   SQLite (cơ sở dữ liệu từ điển cục bộ)
-   Google ML Kit Translation
-   AndroidX Navigation 3
-   kotlinx.serialization (khai báo route điều hướng)

## Architecture

Ứng dụng được tổ chức theo tính năng (package-by-feature), mỗi tính năng chia tiếp theo loại file:

- `app/`: vỏ ứng dụng, chọn màn hình theo trạng thái đăng nhập, điều hướng giữa các màn hình xác thực, ba tab Đọc, Từ đã lưu và Ôn tập (mỗi tab là một vỏ điều hướng giữ back stack riêng), khai báo route
- `auth/`: xác thực
    - `auth/data/`: `AuthApi`, request/response, `TokenManager`, `AuthSession`, `AuthState`
    - `auth/login/`, `auth/register/`: màn hình, ViewModel và UiState
- `article/`: bài báo
    - `article/data/`: `ArticleApi` và các model bài báo
    - `article/list/`: danh sách bài báo theo trang
    - `article/detail/`: chi tiết bài báo
    - `article/reader/`: hiển thị nội dung HTML, chọn từ, gạch chân từ đã lưu
- `translate/`: tra cứu và dịch
    - `translate/state/`: `WordPopupViewModel`, `WordPopupState`, `PhraseState`
    - `translate/engine/`: `PhraseTranslator` (Google ML Kit)
    - `translate/card/`: nội dung thẻ kết quả
    - `translate/fab/`: nút nổi, thẻ mở rộng, vuốt để lưu
- `dictionary/`: cài đặt, đọc dữ liệu từ điển SQLite và xử lý tra cứu các dạng từ
- `vocab/`: từ vựng đã lưu
    - `vocab/data/`: `VocabWord`, `VocabWordDao`, `MeaningFormat`
    - `vocab/ui/`: danh sách, chi tiết từ đã lưu và ViewModel
- `review/`: ôn tập từ vựng
    - `review/data/`: `ReviewGroup`, `ReviewWord` (entity), `ReviewGroupDao`, `ReviewWordDao`, `ReviewGroupRepository`, `ReviewWordRepository`
    - `review/ui/`: `ReviewGroupListScreen`, `ReviewGroupDetailScreen` và các ViewModel của chúng
- `core/`: phần dùng chung
    - `core/database/`: `AppDatabase` (Room, version 3, gồm `VocabWord`, `ReviewGroup`, `ReviewWord`)
    - `core/network/`: địa chỉ backend, Retrofit/OkHttp, gắn token và làm mới token
    - `core/theme/`: màu, kiểu chữ, theme

Phần lớn ứng dụng không có tầng Repository riêng: ViewModel gọi trực tiếp `RetrofitInstance`, DAO Room và các object từ điển. Riêng tính năng Ôn tập có Repository (`ReviewGroupRepository`, `ReviewWordRepository`) nằm giữa DAO và ViewModel, giữ luật nghiệp vụ (chuẩn hóa tên và từ, chặn tên rỗng, dịch lỗi trùng của database thành kết quả có tên).

Luồng dữ liệu cơ bản:

1.  Người dùng thao tác trên màn hình Compose.
2.  ViewModel gọi API thông qua `RetrofitInstance` (`core/network`) và các interface `AuthApi`, `ArticleApi`.
3.  Retrofit gửi HTTP request đến backend.
4.  Response được chuyển thành các model nằm cạnh API (`auth/data/`, `article/data/`).
5.  ViewModel cập nhật `StateFlow`; giao diện quan sát state và hiển thị kết quả.

Với các chức năng từ điển và từ vựng, dữ liệu được xử lý cục bộ trên
thiết bị:

1.  Người dùng chạm hoặc chọn một đoạn văn bản trong bài báo, hoặc nhập từ/cụm từ vào ô tra cứu.
2.  Từ đơn được tra trong cơ sở dữ liệu từ điển SQLite; chức năng tra cứu có thể thử các dạng từ liên quan khi không tìm thấy kết quả chính xác.
3.  Cụm từ được dịch bằng Google ML Kit Translation sau khi mô hình ngôn ngữ cần thiết được tải về.
4.  Từ được lưu sẽ được ghi vào cơ sở dữ liệu Room (`user_vocab.db`).
5.  Màn hình Từ đã lưu đọc dữ liệu từ Room để tìm kiếm, xem, chỉnh sửa
    ghi chú hoặc xóa từ.

Với chức năng nhóm ôn tập, luồng đi qua thêm tầng Repository:

1.  Người dùng nhập tên nhóm trong hộp thoại của `ReviewGroupListScreen`.
2.  `ReviewViewModel.createGroup` chuyển tên cho `ReviewGroupRepository.create`.
3.  Repository cắt dấu cách hai đầu, từ chối tên rỗng, tạo `nameKey` (tên hạ chữ thường) rồi gọi `ReviewGroupDao.insert`.
4.  Database từ chối nếu `nameKey` đã tồn tại (chỉ mục `unique`); Repository trả về `Success`, `EmptyName` hoặc `DuplicateName`.
5.  `ReviewViewModel` đổi kết quả thành lỗi hiển thị dưới ô nhập, hoặc báo thành công để hộp thoại đóng.
6.  Danh sách nhóm là một `Flow` từ Room nên tự cập nhật khi có nhóm mới.
7.  Bấm vào một nhóm thì `ReviewTab` đẩy `ReviewGroupDetailRoute(id)` lên back stack; `ReviewGroupDetailViewModel` đọc nhóm và các từ của nhóm từ Room.

## Project Structure

``` text
com.langly.langly_android
├── LanglyApplication.kt
├── MainActivity.kt
├── app/
│   ├── AuthScreens.kt
│   ├── LanglyApp.kt
│   ├── LoadingScreen.kt
│   ├── MainBars.kt
│   ├── MainContent.kt
│   ├── MainTab.kt
│   ├── ReaderRoutes.kt
│   ├── ReaderTab.kt
│   ├── ReviewRoutes.kt
│   ├── ReviewTab.kt
│   ├── WordRoutes.kt
│   └── WordsTab.kt
├── article/
│   ├── data/
│   │   ├── ArticleApi.kt
│   │   ├── ArticleDetail.kt
│   │   ├── ArticlePageResponse.kt
│   │   └── ArticleSummary.kt
│   ├── detail/
│   │   ├── ArticleDetailContent.kt
│   │   ├── ArticleDetailScreen.kt
│   │   ├── ArticleDetailUiState.kt
│   │   ├── ArticleDetailViewModel.kt
│   │   ├── ArticleMessage.kt
│   │   └── PoweredByGuardian.kt
│   ├── list/
│   │   ├── ArticleListScreen.kt
│   │   ├── ArticleUiState.kt
│   │   └── ArticleViewModel.kt
│   └── reader/
│       ├── ArticleBody.kt
│       ├── SavedWordUnderline.kt
│       └── WordRanges.kt
├── auth/
│   ├── data/
│   │   ├── AuthApi.kt
│   │   ├── AuthResponse.kt
│   │   ├── AuthSession.kt
│   │   ├── AuthState.kt
│   │   ├── LoginRequest.kt
│   │   ├── RefreshRequest.kt
│   │   ├── RegisterRequest.kt
│   │   └── TokenManager.kt
│   ├── login/
│   │   ├── LoginScreen.kt
│   │   ├── LoginUiState.kt
│   │   └── LoginViewModel.kt
│   └── register/
│       ├── RegisterScreen.kt
│       ├── RegisterUiState.kt
│       └── RegisterViewModel.kt
├── core/
│   ├── database/
│   │   └── AppDatabase.kt
│   ├── network/
│   │   ├── ApiConfig.kt
│   │   ├── AuthInterceptor.kt
│   │   ├── RetrofitInstance.kt
│   │   └── TokenAuthenticator.kt
│   └── theme/
│       ├── Color.kt
│       ├── Theme.kt
│       └── Type.kt
├── dictionary/
│   ├── BaseWord.kt
│   ├── DictionaryDatabase.kt
│   ├── DictionaryInstaller.kt
│   ├── DictionaryModels.kt
│   ├── FormAwareLookup.kt
│   └── WordForms.kt
├── review/
│   ├── data/
│   │   ├── ReviewGroup.kt
│   │   ├── ReviewGroupDao.kt
│   │   ├── ReviewGroupRepository.kt
│   │   ├── ReviewWord.kt
│   │   ├── ReviewWordDao.kt
│   │   └── ReviewWordRepository.kt
│   └── ui/
│       ├── ReviewGroupDetailScreen.kt
│       ├── ReviewGroupDetailViewModel.kt
│       ├── ReviewGroupListScreen.kt
│       └── ReviewViewModel.kt
├── translate/
│   ├── card/
│   │   ├── FullContent.kt
│   │   ├── LookupField.kt
│   │   ├── MeaningChips.kt
│   │   ├── PartOfSpeechLabel.kt
│   │   ├── PhraseSection.kt
│   │   ├── ResultSection.kt
│   │   └── TranslateCardContent.kt
│   ├── engine/
│   │   └── PhraseTranslator.kt
│   ├── fab/
│   │   ├── FabButtonContent.kt
│   │   ├── FabLayout.kt
│   │   ├── FabMode.kt
│   │   ├── HandleDrag.kt
│   │   ├── SwipeToSaveCard.kt
│   │   └── TranslateFab.kt
│   └── state/
│       ├── PhraseState.kt
│       ├── WordPopupState.kt
│       └── WordPopupViewModel.kt
└── vocab/
    ├── data/
    │   ├── MeaningFormat.kt
    │   ├── VocabWord.kt
    │   └── VocabWordDao.kt
    └── ui/
        ├── SavedWordListItem.kt
        ├── SavedWordsScreen.kt
        ├── SavedWordsViewModel.kt
        ├── WordDetailContent.kt
        ├── WordDetailScreen.kt
        └── WordDetailViewModel.kt
```

## Authentication

### Đăng ký

- Người dùng nhập email và mật khẩu.
- Ứng dụng kiểm tra định dạng email và yêu cầu mật khẩu tối thiểu 8 ký tự.
- `RegisterViewModel` gửi request đăng ký đến backend qua `AuthApi`.
- Người dùng cần xác nhận đăng ký qua email theo quy trình của backend.

### Đăng nhập

- Người dùng gửi email và mật khẩu đến backend.
- Khi đăng nhập thành công, `LoginViewModel` lưu Access Token và Refresh Token qua `TokenManager` (DataStore).
- Trạng thái xác thực (`AuthState`: `Loading`, `LoggedIn`, `LoggedOut`) lấy từ `TokenManager.authState` và được `LanglyApp` dùng để chọn giữa màn hình đăng nhập và nội dung ứng dụng.


### Đăng nhập Google

`LoginScreen` mở luồng đăng nhập Google bằng AndroidX Browser Custom Tabs.
-   Backend chuyển kết quả đăng nhập về ứng dụng thông qua deep link `ourilang://auth`.
-   `MainActivity` chuyển intent cho `AuthSession.handleRedirect`, nơi đọc các query parameter `access` và `refresh` rồi lưu token thông qua `TokenManager`.

### Làm mới token

- `AuthInterceptor` thêm Access Token vào request được bảo vệ.
- Khi server yêu cầu xác thực lại, `TokenAuthenticator` dùng Refresh Token để yêu cầu token mới.
- Nếu làm mới thành công, ứng dụng lưu token mới và thử lại request ban đầu.
- Nếu server từ chối Refresh Token bằng mã lỗi 4xx, ứng dụng xóa token đã lưu và quay về màn hình đăng nhập.

### Đăng xuất
`AuthSession.logout()` gửi Refresh Token đến endpoint đăng xuất của backend, sau đó xóa token cục bộ để cập nhật trạng thái đăng nhập. Khi đăng xuất, `LanglyApp` đưa cả ba back stack (Đọc, Từ đã lưu, Ôn tập) về màn hình đầu.

## Article System

### Danh sách bài báo
- `ArticleApi` gọi `GET /api/articles`.
- Danh sách được tải theo trang bằng `cursor` và `size`.
- `ArticleViewModel` quản lý trạng thái tải, lỗi, làm mới và tải thêm dữ liệu.

### Chi tiết bài báo
- `ArticleApi` gọi `GET /api/articles/{id}`.
- `ArticleDetailViewModel` quản lý trạng thái đang tải, thành công, lỗi mạng và bài báo không còn tồn tại.
- `ArticleDetailScreen` hiển thị các trạng thái của bài báo; `ArticleDetailContent` dựng tiêu đề, tác giả, ngày đăng và nội dung.
- `ArticleBody` (`article/reader/`) chịu trách nhiệm hiển thị phần nội dung bài báo.
- `ArticleBody` chuyển nội dung HTML thành văn bản có định dạng, cho phép chạm vào một từ hoặc nhấn giữ và kéo để chọn đoạn văn bản.
- Những từ đã lưu được đánh dấu trong nội dung bài báo thông qua dữ liệu từ `WordPopupViewModel` (`SavedWordUnderline.kt`, ranh giới từ ở `WordRanges.kt`).

## Dictionary & Translation

### Tra cứu từ đơn

-   Dữ liệu từ điển được đóng gói trong`app/src/main/assets/dictionary_en_vi.db`.
-   `DictionaryInstaller` cài đặt cơ sở dữ liệu từ assets vào thư mục database của ứng dụng và cài lại khi `DICT_VERSION` tăng.
-   `DictionaryDatabase` truy vấn từ, nghĩa, từ loại, ví dụ và phiên âm từ SQLite.
-   `FormAwareLookup` thử tra cứu chính xác trước, sau đó thử các dạng từ được tạo bởi `WordForms`.
-   `BaseWord` hỗ trợ tìm từ gốc khi kết quả tra cứu có dạng biến đổi.

### Dịch cụm từ

-   `PhraseTranslator` sử dụng Google ML Kit Translation với ngôn ngữ nguồn English và ngôn ngữ đích Vietnamese.
-   Nếu mô hình dịch tiếng Việt chưa có trên thiết bị, ứng dụng tải mô hình trước khi dịch.
-   Trạng thái tải mô hình, dịch thành công hoặc lỗi được biểu diễn qua `PhraseState` (`translate/state/PhraseState.kt`) trong `WordPopupViewModel`.

### Giao diện tra cứu

-   `ArticleBody` gửi từ/cụm từ được chọn đến `WordPopupViewModel`.
-   Người dùng cũng có thể nhập từ hoặc cụm từ thủ công trong giao diện
    tra cứu.
-   `TranslateFab` hiển thị nút tra cứu và nội dung tra cứu dạng thẻ có
    thể mở rộng; nội dung thẻ nằm trong `translate/card/`.

## Vocabulary Management

-   `AppDatabase` (`core/database/`) tạo cơ sở dữ liệu Room cục bộ tên `user_vocab.db`, hiện ở version 3 và chứa ba bảng: `vocab_words`, `review_groups` và `review_words`.
-   Hai migration `MIGRATION_1_2` (tạo `review_groups`) và `MIGRATION_2_3` (tạo `review_words`) nâng cấp database mà vẫn giữ nguyên dữ liệu `vocab_words`.
-   `VocabWord` (`vocab/data/`) biểu diễn một mục từ đã lưu, gồm từ, nghĩa, ghi chú và
    thời điểm lưu.
-   `VocabWordDao` cung cấp thao tác thêm, lấy danh sách, tìm kiếm, lấy
    chi tiết, đếm số lần lưu, cập nhật và xóa từ.
-   `MeaningFormat.kt` quy định cách lưu nhiều nghĩa trong một cột (mỗi nghĩa một dòng).
-   `WordPopupViewModel` lưu từ được tra cứu vào Room.
-   `SavedWordsViewModel` quản lý truy vấn tìm kiếm, chọn nhiều từ, xóa và hoàn tác xóa.
-   `WordDetailViewModel` đọc một mục từ theo id và lưu ghi chú chỉnh sửa.
-   `SavedWordsScreen` hiển thị danh sách từ đã lưu; `WordDetailScreen` hiển thị chi tiết
    từ (nghĩa, ghi chú, thời điểm lưu) và cho sửa ghi chú hoặc xóa.

## Review (Ôn tập)

Trạng thái hiện tại: đã làm phần tạo nhóm, danh sách nhóm, màn hình một nhóm và tầng dữ liệu của từ ôn. Chưa làm: màn hình chọn từ đã lưu để thêm vào nhóm, phiên ôn tập, lịch ôn SM-2 và thống kê.

### Điều hướng

-   `MainTab.REVIEW` là tab thứ ba; `MainBottomBar` có nút "Ôn tập" và `MainContent` dựng `ReviewTab` với khóa trạng thái riêng `tab_review`.
-   `ReviewTab` (`app/`) là vỏ điều hướng giống `ReaderTab` và `WordsTab`: giữ `reviewBackStack` do `LanglyApp` truyền xuống, dùng `NavDisplay` để chọn màn hình theo route.
-   `ReviewRoutes.kt` khai báo `ReviewGroupListRoute` (danh sách nhóm) và `ReviewGroupDetailRoute(id)` (một nhóm).

### Dữ liệu (`review/data/`)

-   `ReviewGroup` (bảng `review_groups`): `id` (tự tăng), `name` (tên hiển thị), `nameKey` (tên hạ chữ thường để so sánh), `createdAt` (mili giây). Chỉ mục `unique` trên `nameKey`.
-   `ReviewWord` (bảng `review_words`): `id`, `groupId`, `word`, `wordKey`, `meaning`, `status` (`ReviewStatus.IN_PROGRESS` hoặc `DONE`), `addedAt`. Khóa ngoại `groupId` tới `review_groups` với `ON DELETE CASCADE` (xóa nhóm thì xóa từ trong nhóm); chỉ mục `unique` trên `wordKey` (một từ chỉ thuộc một nhóm). Từ là bản sao độc lập với `vocab_words`.
-   `ReviewGroupDao`: `insert`, `observeAll` (`createdAt` giảm dần), `observeById`.
-   `ReviewWordDao`: `insertAll` (bỏ qua dòng trùng `wordKey`), `observeByGroup`, `observeAllWordKeys`.
-   `ReviewGroupRepository.create` cắt dấu cách hai đầu, từ chối tên rỗng, tạo `nameKey` bằng `lowercase()` và bắt `SQLiteConstraintException` để trả về `DuplicateName`. Kết quả gồm `CreateGroupResult.Success`, `EmptyName`, `DuplicateName`.
-   `ReviewWordRepository.addWords` chuẩn hóa từ, bỏ từ rỗng và từ trùng trong cùng lần thêm, trả về số dòng thực sự được thêm; `usedWordKeys` là tập các từ đã nằm trong một nhóm.

### Giao diện (`review/ui/`)

-   `ReviewViewModel` (`AndroidViewModel`) giữ `groups` (`null` khi đang tải, danh sách rỗng khi chưa có nhóm) và `nameError` (`NameError.EMPTY` hoặc `NameError.DUPLICATE`).
-   `ReviewGroupListScreen` hiển thị ba trạng thái: đang tải, chưa có nhóm (kèm nút Tạo nhóm) và danh sách nhóm; bấm vào nhóm thì mở màn hình nhóm. Hộp thoại nhập tên giữ tên đang gõ và chỉ đóng khi tạo thành công.
-   `ReviewGroupDetailViewModel` (tạo bằng factory với `groupId`) giữ `group` và `words` của nhóm đang xem.
-   `ReviewGroupDetailScreen` hiển thị tên nhóm và các từ trong nhóm, có nút Quay lại.

### Luật tên nhóm

-   Tên không được rỗng và không được trùng; "Từ vựng", "từ vựng" và "Từ vựng " là cùng một tên.
-   Database phán quyết bằng chỉ mục `unique`; việc chuẩn hóa tên do Kotlin làm vì so sánh không phân biệt hoa thường có sẵn của SQLite chỉ đúng với chữ Latin không dấu.

## Backend Connection

Cấu hình địa chỉ backend hiện tại nằm trong `core/network/ApiConfig.kt`:

```kotlin
const val BASE_URL = "http://10.0.2.2:8080/"
const val GOOGLE_LOGIN_URL = "http://localhost:8080/oauth2/authorization/google"
```

`BASE_URL` được `RetrofitInstance` dùng cho mọi API; `GOOGLE_LOGIN_URL` được `LoginScreen` mở trong Custom Tab để đăng nhập Google.

`10.0.2.2` là địa chỉ đặc biệt thường dùng để Android Emulator truy cập máy chủ chạy trên máy tính host. Khi chạy trên điện thoại thật hoặc môi trường triển khai khác, cần đổi sang địa chỉ backend mà thiết bị có thể truy cập được (cả hai hằng số). Cấu hình cho phép HTTP không mã hóa tới `10.0.2.2` nằm trong `res/xml/network_security_config.xml`.

Các endpoint ứng dụng đang khai báo:
- `POST /api/auth/login`
- `POST /api/auth/register`
- `POST /api/auth/resend-verification`
- `POST /api/auth/refresh`
- `POST /api/auth/logout`
- `GET /api/articles`
- `GET /api/articles/{id}`