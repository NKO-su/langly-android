# Ourilang Mobile

## Overview
Ourilang là ứng dụng Android hỗ trợ học ngoại ngữ thông qua nội dung đọc thực tế, hiện sử dụng bài báo từ The Guardian. Ứng dụng kết nối với Ourilang Backend để xác thực người dùng và tải nội dung bài báo.

## Requirements

-   `minSdk` 26, `targetSdk` 37, phiên bản ứng dụng 1.0
-   Backend Ourilang đang chạy và truy cập được từ thiết bị (xem mục Backend Connection)

## Features

-   Đăng ký tài khoản bằng email và mật khẩu
-   Kiểm tra định dạng email và độ dài mật khẩu ở phía ứng dụng
-   Đăng nhập bằng email và mật khẩu
-   Đăng nhập Google thông qua AndroidX Browser Custom Tabs và deep link `ourilang://auth`
-   Gửi lại email xác nhận đăng ký bằng nút trên màn "Kiểm tra email"
-   Lưu Access Token và Refresh Token trên thiết bị
-   Tự động làm mới Access Token khi request gặp lỗi xác thực và thử lại request
-   Đăng xuất từ màn Cài đặt (mở từ thanh trên; hiện màn này chỉ có nút Đăng xuất)
-   Tách dữ liệu cục bộ theo tài khoản: mỗi tài khoản dùng một file Room riêng, đổi tài khoản không thấy dữ liệu của nhau; file `user_vocab.db` của bản cũ được giao cho tài khoản đầu tiên mở app sau khi cập nhật
-   Lấy danh sách bài báo theo từng trang, nhóm theo tháng và hiển thị thứ trong tuần của ngày đăng
-   Xem chi tiết bài báo
-   Hiển thị thông báo khi không tải được bài báo hoặc bài báo không còn tồn tại
-   Hiển thị nhận diện "Powered by The Guardian"
-   Chuyển đổi giữa bốn khu vực Trang chủ, Đọc, Từ đã lưu và Ôn tập trên thanh điều hướng dưới; ba khu vực Đọc, Từ đã lưu, Ôn tập có back stack riêng (Navigation 3)
-   Trang chủ hiển thị thống kê ôn tập 53 tuần dạng lưới; bấm vào một ô để xem ngày và số từ đã ôn xong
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
-   Hiển thị danh sách nhóm ôn tập, nhóm mới tạo nằm trên cùng, có trạng thái đang tải và trạng thái chưa có nhóm, kèm tổng số từ và số từ đến hạn của từng nhóm
-   Thêm từ đã lưu vào nhóm ôn tập (mỗi từ chỉ thuộc một nhóm); gỡ từ khỏi nhóm và xóa nhóm, có hộp thoại xác nhận
-   Phiên ôn tập: xem nghĩa, gõ lại từ, xem đáp án rồi tự chấm một trong 4 mức
-   Lên lịch ôn theo thuật toán SM-2 và ghi lại lịch sử chấm điểm
-   Nâng cấp cơ sở dữ liệu Room từ version 1 lên 7 bằng migration, giữ nguyên từ đã lưu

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

- `app/`: vỏ ứng dụng; `LanglyApp` chọn màn hình theo trạng thái đăng nhập, `SignedInApp` là khung bốn tab sau khi đăng nhập
    - `app/navigation/`: khai báo bốn tab; ba tab Đọc, Từ đã lưu, Ôn tập giữ back stack riêng và khai báo route
    - `app/bars/`: thanh trên và thanh điều hướng dưới
    - `app/session/`: `AccountSession` (mở database đúng tài khoản rồi mới dựng nội dung) và `SessionViewModelStores` (mỗi tài khoản một kho ViewModel)
    - `app/settings/`: `SettingsScreen` (nút Đăng xuất)
- `auth/`: xác thực
    - `auth/data/`: `AuthApi`, `AuthRepository`, `TokenManager`, `AuthSession`, `AuthTokenProvider`, `JwtPayload` (đọc email từ token); request/response trong `dto/`
    - `auth/ui/`: `AuthState`, màn hình đăng nhập (`login/`) và đăng ký (`register/`)
- `article/`: bài báo
    - `article/data/`: `ArticleApi`, `ArticleRepository` và các model bài báo
    - `article/ui/list/`, `article/ui/detail/`: danh sách (nhóm theo tháng, `ArticleListDates` đổi ngày sang múi giờ máy) và chi tiết bài báo
    - `article/ui/reader/`: hiển thị nội dung HTML, chọn từ, gạch chân từ đã lưu
- `translate/`: tra cứu và dịch
    - `translate/state/`: `WordPopupViewModel`, `WordPopupState`, `PhraseState`
    - `translate/engine/`: `PhraseTranslator` (Google ML Kit)
    - `translate/card/`: nội dung thẻ kết quả
    - `translate/fab/`: nút nổi, thẻ mở rộng, vuốt để lưu
- `dictionary/`: từ điển cục bộ
    - `dictionary/data/`: cài đặt và đọc cơ sở dữ liệu SQLite
    - `dictionary/lookup/`: `DictionaryRepository`, xử lý các dạng từ và tìm từ gốc
- `vocab/`: từ vựng đã lưu
    - `vocab/data/`: `VocabWord`, `VocabWordDao`, `VocabRepository`, `MeaningFormat`
    - `vocab/ui/list/`, `vocab/ui/detail/`: danh sách và chi tiết từ đã lưu
- `review/`: ôn tập từ vựng
    - `review/data/`: các entity, DAO, `ReviewGroupRepository`, `ReviewWordRepository`
    - `review/domain/`: `Sm2Scheduler`, `ReviewQueue` (logic thuần, không phụ thuộc Android)
    - `review/ui/`: `groups/`, `detail/`, `pick/`, `session/`
- `home/`: trang chủ
    - `home/domain/`: `ReviewHeatmap` (gom lịch sử ôn theo ngày, logic thuần)
    - `home/ui/`: `HomeScreen`, `HomeViewModel`
- `core/`: phần dùng chung
    - `core/database/`: `AppDatabase` (Room, version 7) và `AccountDatabaseFiles` (đặt tên file database theo tài khoản)
    - `core/layout/`: `LocalBottomBarInset` (khoảng đệm cho thanh điều hướng dưới)
    - `core/network/`: địa chỉ backend, Retrofit/OkHttp, gắn token và làm mới token
    - `core/theme/`: màu, kiểu chữ, theme

ViewModel không gọi trực tiếp API hay DAO mà đi qua Repository: `AuthRepository`, `ArticleRepository`, `DictionaryRepository`, `VocabRepository`, `ReviewGroupRepository`, `ReviewWordRepository`.

`core/network` không import feature nào. Nó khai báo interface `TokenProvider`; `AuthTokenProvider` (`auth/data/`) hiện thực interface này và được `LanglyApplication` truyền vào `RetrofitInstance`. Mỗi feature tự tạo API của mình từ `RetrofitInstance.retrofit`.

Luồng dữ liệu cơ bản:

1.  Người dùng thao tác trên màn hình Compose.
2.  ViewModel gọi Repository; Repository gọi `AuthApi` hoặc `ArticleApi`.
3.  Retrofit gửi HTTP request đến backend.
4.  Response được chuyển thành các model nằm cạnh API (`auth/data/`, `article/data/`).
5.  ViewModel cập nhật `StateFlow`; giao diện quan sát state và hiển thị kết quả.

Với các chức năng từ điển và từ vựng, dữ liệu được xử lý cục bộ trên
thiết bị:

1.  Người dùng chạm hoặc chọn một đoạn văn bản trong bài báo, hoặc nhập từ/cụm từ vào ô tra cứu.
2.  Từ đơn được tra trong cơ sở dữ liệu từ điển SQLite; chức năng tra cứu có thể thử các dạng từ liên quan khi không tìm thấy kết quả chính xác.
3.  Cụm từ được dịch bằng Google ML Kit Translation sau khi mô hình ngôn ngữ cần thiết được tải về.
4.  Từ được lưu sẽ được ghi vào cơ sở dữ liệu Room của tài khoản đang đăng nhập (`vocab_<hash>.db`).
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
│   ├── bars/
│   │   ├── MainBottomBar.kt
│   │   └── MainTopBar.kt
│   ├── LanglyApp.kt
│   ├── LoadingScreen.kt
│   ├── MainContent.kt
│   ├── navigation/
│   │   ├── MainTab.kt
│   │   ├── ReaderRoutes.kt
│   │   ├── ReaderTab.kt
│   │   ├── ReviewRoutes.kt
│   │   ├── ReviewTab.kt
│   │   ├── WordRoutes.kt
│   │   └── WordsTab.kt
│   ├── session/
│   │   ├── AccountSession.kt
│   │   └── SessionViewModelStores.kt
│   ├── settings/
│   │   └── SettingsScreen.kt
│   └── SignedInApp.kt
├── article/
│   ├── data/
│   │   ├── ArticleApi.kt
│   │   ├── ArticleDetail.kt
│   │   ├── ArticlePageResponse.kt
│   │   ├── ArticleRepository.kt
│   │   └── ArticleSummary.kt
│   └── ui/
│       ├── detail/
│       │   ├── ArticleDetailContent.kt
│       │   ├── ArticleDetailScreen.kt
│       │   ├── ArticleDetailUiState.kt
│       │   ├── ArticleDetailViewModel.kt
│       │   ├── ArticleMessage.kt
│       │   └── PoweredByGuardian.kt
│       ├── list/
│       │   ├── ArticleListDates.kt
│       │   ├── ArticleListItem.kt
│       │   ├── ArticleListScreen.kt
│       │   ├── ArticleUiState.kt
│       │   └── ArticleViewModel.kt
│       └── reader/
│           ├── ArticleBody.kt
│           ├── SavedWordUnderline.kt
│           └── WordRanges.kt
├── auth/
│   ├── data/
│   │   ├── AuthApi.kt
│   │   ├── AuthRepository.kt
│   │   ├── AuthSession.kt
│   │   ├── AuthTokenProvider.kt
│   │   ├── dto/
│   │   │   ├── AuthResponse.kt
│   │   │   ├── LoginRequest.kt
│   │   │   ├── RefreshRequest.kt
│   │   │   └── RegisterRequest.kt
│   │   ├── JwtPayload.kt
│   │   └── TokenManager.kt
│   └── ui/
│       ├── AuthState.kt
│       ├── login/
│       │   ├── LoginScreen.kt
│       │   ├── LoginUiState.kt
│       │   └── LoginViewModel.kt
│       └── register/
│           ├── RegisterScreen.kt
│           ├── RegisterUiState.kt
│           └── RegisterViewModel.kt
├── core/
│   ├── database/
│   │   ├── AccountDatabaseFiles.kt
│   │   └── AppDatabase.kt
│   ├── layout/
│   │   └── LocalBottomBarInset.kt
│   ├── network/
│   │   ├── ApiConfig.kt
│   │   ├── AuthInterceptor.kt
│   │   ├── RetrofitInstance.kt
│   │   ├── TokenAuthenticator.kt
│   │   └── TokenProvider.kt
│   └── theme/
│       ├── Color.kt
│       ├── Theme.kt
│       └── Type.kt
├── dictionary/
│   ├── data/
│   │   ├── DictionaryDatabase.kt
│   │   ├── DictionaryInstaller.kt
│   │   └── DictionaryModels.kt
│   └── lookup/
│       ├── BaseWord.kt
│       ├── DictionaryRepository.kt
│       ├── FormAwareLookup.kt
│       └── WordForms.kt
├── home/
│   ├── domain/
│   │   └── ReviewHeatmap.kt
│   └── ui/
│       ├── HomeScreen.kt
│       └── HomeViewModel.kt
├── review/
│   ├── data/
│   │   ├── ReviewGroup.kt
│   │   ├── ReviewGroupCount.kt
│   │   ├── ReviewGroupDao.kt
│   │   ├── ReviewGroupRepository.kt
│   │   ├── ReviewLog.kt
│   │   ├── ReviewLogDao.kt
│   │   ├── ReviewWord.kt
│   │   ├── ReviewWordDao.kt
│   │   ├── ReviewWordItem.kt
│   │   └── ReviewWordRepository.kt
│   ├── domain/
│   │   ├── ReviewQueue.kt
│   │   └── Sm2Scheduler.kt
│   └── ui/
│       ├── detail/
│       │   ├── ReviewGroupDetailScreen.kt
│       │   └── ReviewGroupDetailViewModel.kt
│       ├── groups/
│       │   ├── ReviewGroupListScreen.kt
│       │   └── ReviewGroupListViewModel.kt
│       ├── pick/
│       │   ├── PickWordsScreen.kt
│       │   └── PickWordsViewModel.kt
│       └── session/
│           ├── ReviewSessionScreen.kt
│           └── ReviewSessionViewModel.kt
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
    │   ├── VocabRepository.kt
    │   ├── VocabWord.kt
    │   └── VocabWordDao.kt
    └── ui/
        ├── detail/
        │   ├── WordDetailContent.kt
        │   ├── WordDetailScreen.kt
        │   └── WordDetailViewModel.kt
        └── list/
            ├── SavedWordListItem.kt
            ├── SavedWordsScreen.kt
            └── SavedWordsViewModel.kt
```

## Account Session

-   Mỗi tài khoản có `accountKey` là email (chữ thường) lấy từ trường `sub` của Refresh Token, do `JwtPayload` giải mã và `TokenManager.authState` phát ra dưới dạng `AuthState.LoggedIn(accountKey)`.
-   `LanglyApp` gọi `SessionViewModelStores.clearExcept(accountKey)` để chỉ giữ kho ViewModel của tài khoản hiện tại.
-   `AccountSession` gọi `AppDatabase.openFor(accountKey)` và chỉ dựng `SignedInApp` khi database đã mở xong; trong lúc chờ hiển thị `LoadingScreen`.
-   Tên file database do `AccountDatabaseFiles.nameFor` tạo: `vocab_` cộng 16 ký tự đầu của SHA-256 của email. Hai tài khoản trên cùng máy dùng hai file khác nhau.
-   `AccountDatabaseFiles.claimLegacy` đổi tên file `user_vocab.db` của bản cũ thành file của tài khoản đầu tiên mở database.
-   Khi đăng xuất, `LanglyApp` hủy kho ViewModel và đóng database; file database vẫn còn trên máy, đăng nhập lại cùng tài khoản sẽ thấy lại dữ liệu.

## Authentication

### Đăng ký

- Người dùng nhập email và mật khẩu.
- Ứng dụng kiểm tra định dạng email và yêu cầu mật khẩu tối thiểu 8 ký tự.
- `RegisterViewModel` gửi request đăng ký đến backend qua `AuthRepository`.
- Người dùng cần xác nhận đăng ký qua email theo quy trình của backend.
- Nếu chưa nhận được email, nút "Gửi lại email" gọi `RegisterViewModel.resend`; backend giới hạn cách nhau 60 giây, tối đa 5 lần trong 30 phút.

### Đăng nhập

- Người dùng gửi email và mật khẩu đến backend.
- Khi đăng nhập thành công, `AuthRepository` lưu Access Token và Refresh Token qua `TokenManager` (DataStore).
- Trạng thái xác thực (`AuthState`: `Loading`, `LoggedIn(accountKey)`, `LoggedOut`) lấy từ `TokenManager.authState` và được `LanglyApp` dùng để chọn giữa màn hình đăng nhập và nội dung ứng dụng.


### Đăng nhập Google

`LoginScreen` mở luồng đăng nhập Google bằng AndroidX Browser Custom Tabs.
-   Backend chuyển kết quả đăng nhập về ứng dụng thông qua deep link `ourilang://auth`.
-   `MainActivity` chuyển intent cho `AuthSession.handleRedirect`, nơi đọc các query parameter `access` và `refresh` rồi lưu token thông qua `AuthRepository`.

### Làm mới token

- `AuthInterceptor` thêm Access Token vào request được bảo vệ.
- Khi server yêu cầu xác thực lại, `TokenAuthenticator` gọi `TokenProvider.refreshAccessToken()`; `AuthTokenProvider` dùng Refresh Token để yêu cầu token mới.
- Nếu làm mới thành công, ứng dụng lưu token mới và thử lại request ban đầu.
- Nếu server từ chối Refresh Token bằng mã lỗi 4xx, ứng dụng xóa token đã lưu và quay về màn hình đăng nhập.

### Đăng xuất
`AuthSession.logout()` chuyển cho `AuthRepository`, nơi gửi Refresh Token đến endpoint đăng xuất của backend rồi xóa token cục bộ để cập nhật trạng thái đăng nhập. Nút đăng xuất nằm ở `SettingsScreen`. Khi trạng thái chuyển sang `LoggedOut`, `LanglyApp` hủy các ViewModel của phiên và đóng database của tài khoản, nên khi đăng nhập lại ba tab Đọc, Từ đã lưu, Ôn tập bắt đầu từ màn hình đầu.

## Article System

### Danh sách bài báo
- `ArticleApi` gọi `GET /api/articles`.
- Danh sách được tải theo trang bằng `cursor` và `size`.
- `ArticleViewModel` quản lý trạng thái tải, lỗi, làm mới và tải thêm dữ liệu.
- `ArticleListScreen` nhóm bài theo tháng; `ArticleListItem` vẽ một dòng bài; `ArticleListDates` đổi ngày đăng sang múi giờ của máy và tạo nhãn thứ, tháng.

### Chi tiết bài báo
- `ArticleApi` gọi `GET /api/articles/{id}`.
- `ArticleDetailViewModel` quản lý trạng thái đang tải, thành công, lỗi mạng và bài báo không còn tồn tại.
- `ArticleDetailScreen` hiển thị các trạng thái của bài báo; `ArticleDetailContent` dựng tiêu đề, tác giả, ngày đăng và nội dung.
- `ArticleBody` (`article/ui/reader/`) chịu trách nhiệm hiển thị phần nội dung bài báo.
- `ArticleBody` chuyển nội dung HTML thành văn bản có định dạng, cho phép chạm vào một từ hoặc nhấn giữ và kéo để chọn đoạn văn bản.
- Những từ đã lưu được đánh dấu trong nội dung bài báo thông qua dữ liệu từ `WordPopupViewModel` (`SavedWordUnderline.kt`, ranh giới từ ở `WordRanges.kt`).

## Dictionary & Translation

### Tra cứu từ đơn

-   Dữ liệu từ điển được đóng gói trong`app/src/main/assets/dictionary_en_vi.db`.
-   `DictionaryInstaller` cài đặt cơ sở dữ liệu từ assets vào thư mục database của ứng dụng và cài lại khi `DICT_VERSION` tăng.
-   `DictionaryDatabase` truy vấn từ, nghĩa, từ loại, ví dụ và phiên âm từ SQLite.
-   `FormAwareLookup` thử tra cứu chính xác trước, sau đó thử các dạng từ được tạo bởi `WordForms`.
-   `BaseWord` hỗ trợ tìm từ gốc khi kết quả tra cứu có dạng biến đổi.
-   `DictionaryRepository` chờ từ điển cài xong, rồi trả về các nghĩa và từ gốc cho `WordPopupViewModel`.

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

-   `AppDatabase` (`core/database/`) mở cơ sở dữ liệu Room cục bộ của tài khoản đang đăng nhập (tên file `vocab_<hash>.db`, xem mục Account Session), hiện ở version 7 và chứa bốn bảng: `vocab_words`, `review_groups`, `review_words` và `review_logs`.
-   Sáu migration (`MIGRATION_1_2` đến `MIGRATION_6_7`) giữ nguyên dữ liệu `vocab_words`. Riêng `MIGRATION_3_4` tạo lại bảng `review_words`, nên các từ ôn tạo ở version 3 bị xóa.
-   `VocabWord` (`vocab/data/`) biểu diễn một mục từ đã lưu, gồm từ, nghĩa, ghi chú và
    thời điểm lưu.
-   `VocabWordDao` cung cấp thao tác thêm, lấy danh sách, tìm kiếm, lấy
    chi tiết, đếm số lần lưu, cập nhật và xóa từ.
-   `MeaningFormat.kt` quy định cách lưu nhiều nghĩa trong một cột (mỗi nghĩa một dòng).
-   `VocabRepository` là lớp trung gian duy nhất giữa các ViewModel và `VocabWordDao`.
-   `WordPopupViewModel` lưu từ được tra cứu qua `VocabRepository`.
-   `SavedWordsViewModel` quản lý truy vấn tìm kiếm, chọn nhiều từ, xóa và hoàn tác xóa.
-   `WordDetailViewModel` đọc một mục từ theo id và lưu ghi chú chỉnh sửa.
-   `SavedWordsScreen` hiển thị danh sách từ đã lưu; `WordDetailScreen` hiển thị chi tiết
    từ (nghĩa, ghi chú, thời điểm lưu) và cho sửa ghi chú hoặc xóa.

## Review (Ôn tập)

Đã có: nhóm ôn tập, chọn từ đã lưu để thêm vào nhóm, gỡ từ, xóa nhóm, phiên ôn tập, lịch ôn SM-2, lịch sử chấm và thống kê trên Trang chủ.

### Điều hướng

-   `ReviewTab` (`app/navigation/`) giữ back stack của tab Ôn tập.
-   `ReviewRoutes.kt` khai báo `ReviewGroupListRoute`, `ReviewGroupDetailRoute(id)`, `PickWordsRoute(groupId)` và `ReviewSessionRoute(groupId)`.

### Dữ liệu (`review/data/`)

-   `ReviewGroup` (bảng `review_groups`): tên hiển thị, `nameKey` (tên hạ chữ thường, `unique`) và thời điểm tạo.
-   `ReviewWord` (bảng `review_words`): liên kết một từ đã lưu (`sourceWordId`, `unique`) với một nhóm, kèm `easeFactor`, `intervalDays`, `repetitions`, `dueAt`. Xóa nhóm hoặc xóa từ đã lưu thì dòng này bị xóa theo (`ON DELETE CASCADE`).
-   `ReviewLog` (bảng `review_logs`): mỗi lần chấm một dòng; `completed` đánh dấu lần chấm làm thẻ rời phiên. Lịch sử được giữ lại khi xóa từ hoặc nhóm.
-   `ReviewWordItem`: dữ liệu ghép từ `review_words` và `vocab_words` để hiển thị.
-   `ReviewGroupCount`: tổng số từ và số từ đến hạn của một nhóm, dùng cho danh sách nhóm.

### Thêm từ vào nhóm

`PickWordsViewModel` hiển thị các từ đã lưu chưa thuộc nhóm nào. Từ mới thêm đến hạn ôn ngay.

### Phiên ôn tập

1.  `ReviewSessionViewModel` lấy các thẻ đến hạn (`dueAt <= now`) của nhóm.
2.  Màn hình hiển thị nghĩa; người dùng gõ từ rồi xem đáp án.
3.  Người dùng tự chấm: 1 Nhớ rõ, 2 Nhớ được, 3 Khó, 4 Quên. Mỗi lần chấm được ghi vào `review_logs`.
4.  `ReviewQueue` quyết định thẻ quay lại lúc nào:
    -   Mức 4, 3, 2: chèn lại sau tối đa 2, 4, 8 thẻ.
    -   Mức 1 ở lần hiện đầu tiên: đưa xuống cuối hàng.
    -   Thẻ rời phiên khi được chấm mức 1 từ lần hiện thứ hai, hoặc đã hiện 6 lần.
5.  Khi thẻ rời phiên, `Sm2Scheduler` tính lịch mới dựa trên **mức chấm đầu tiên** trong phiên:
    -   Mức 4: ôn lại sau 1 ngày, đếm lại từ đầu.
    -   Mức khác: 1 ngày, rồi 6 ngày, sau đó nhân với `easeFactor` (tối thiểu 1.3).

### Luật tên nhóm

-   Tên không được rỗng và không được trùng; "Từ vựng", "từ vựng" và "Từ vựng " là cùng một tên.
-   Database phán quyết bằng chỉ mục `unique`; việc chuẩn hóa tên do Kotlin làm vì so sánh không phân biệt hoa thường có sẵn của SQLite chỉ đúng với chữ Latin không dấu.

## Thống kê ôn tập (Trang chủ)

1.  `ReviewLogDao.observeCompleted` lấy các lần ôn xong trong 53 tuần gần nhất.
2.  `ReviewHeatmap.build` đếm số từ khác nhau theo từng ngày và chia 5 mức màu (0 đến 4).
3.  `HomeViewModel` phát kết quả qua `StateFlow`; ngày hiện tại được lấy lại mỗi khi màn hình hiện lại.
4.  Tổng số hiển thị là số lượt từ: một từ ôn xong ở hai ngày được tính hai lượt.

## Testing

`VocabWordDaoTest` (`app/src/androidTest/`) kiểm tra DAO từ vựng, cần emulator hoặc thiết bị thật:

``` text
.\gradlew connectedDebugAndroidTest
```

Chưa có test cho `Sm2Scheduler`, `ReviewQueue`, `ReviewHeatmap` và `WordForms`; đây là các hàm thuần Kotlin nên có thể viết unit test trong `app/src/test/`.

## Backend Connection

Cấu hình địa chỉ backend hiện tại nằm trong `core/network/ApiConfig.kt`:

```kotlin
const val BASE_URL = "http://10.0.2.2:8080/"
const val GOOGLE_LOGIN_URL = "http://localhost:8080/oauth2/authorization/google"
```

`BASE_URL` được `RetrofitInstance` dùng cho mọi API; `GOOGLE_LOGIN_URL` được `LoginScreen` mở trong Custom Tab để đăng nhập Google.

`10.0.2.2` là địa chỉ đặc biệt thường dùng để Android Emulator truy cập máy chủ chạy trên máy tính host. Khi chạy trên điện thoại thật hoặc môi trường triển khai khác, cần đổi sang địa chỉ backend mà thiết bị có thể truy cập được (cả hai hằng số). Cấu hình cho phép HTTP không mã hóa tới `10.0.2.2` nằm trong `res/xml/network_security_config.xml`. Trên Android Emulator, `localhost` trong `GOOGLE_LOGIN_URL` trỏ về chính emulator chứ không phải máy host, nên đăng nhập Google có thể cần địa chỉ khác mà trình duyệt trên emulator truy cập được tới backend.

Với điện thoại thật cắm USB, có thể đổi `BASE_URL` và miền trong `network_security_config.xml` thành `localhost`, rồi chạy `adb reverse tcp:8080 tcp:8080`.

Các endpoint ứng dụng đang khai báo:
- `POST /api/auth/login`
- `POST /api/auth/register`
- `POST /api/auth/resend-verification`
- `POST /api/auth/refresh`
- `POST /api/auth/logout`
- `GET /api/articles`
- `GET /api/articles/{id}`