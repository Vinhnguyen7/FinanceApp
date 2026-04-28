# Personal Finance Manager App

Ứng dụng quản lý tài chính cá nhân — Dự án Intern Android

## Tech Stack
- **Kotlin** — ngôn ngữ chính
- **MVVM + Clean Architecture** — UI / Domain / Data layers
- **Room Database** — local storage
- **Coroutines + StateFlow** — async & reactive UI
- **MPAndroidChart** — biểu đồ tài chính
- **Navigation Component** — điều hướng Fragment
- **Material Design** — UI components

## Cách mở project

1. Clone/extract project
2. Mở **Android Studio**
3. File → Open → chọn thư mục `FinanceApp`
4. Đợi Gradle sync xong (lần đầu mất ~2-3 phút tải dependencies)
5. Run app trên emulator hoặc thiết bị thật (minSdk 24 = Android 7.0)

## Cấu trúc thư mục

```
app/src/main/java/com/example/financeapp/
│
├── data/                          ← Data Layer
│   ├── local/
│   │   ├── entity/
│   │   │   └── TransactionEntity.kt    ← Room table mapping
│   │   ├── dao/
│   │   │   └── TransactionDao.kt       ← SQL queries
│   │   └── database/
│   │       └── AppDatabase.kt          ← Room DB singleton
│   └── repository/
│       └── TransactionRepositoryImpl.kt ← implements Domain interface
│
├── domain/                        ← Domain Layer (business logic)
│   ├── model/
│   │   └── Transaction.kt              ← domain model (thuần Kotlin)
│   ├── repository/
│   │   └── TransactionRepository.kt   ← interface (dependency inversion)
│   └── usecase/
│       ├── GetAllTransactionsUseCase.kt
│       ├── AddTransactionUseCase.kt    ← có validate logic
│       ├── DeleteTransactionUseCase.kt
│       ├── GetSummaryUseCase.kt        ← combine 2 Flow
│       └── GetCategoryExpenseUseCase.kt ← tính % cho PieChart
│
├── presentation/                  ← UI Layer
│   ├── viewmodel/
│   │   ├── TransactionViewModel.kt     ← StateFlow, UiState
│   │   └── TransactionViewModelFactory.kt
│   ├── adapter/
│   │   └── TransactionAdapter.kt       ← ListAdapter + DiffUtil
│   └── ui/
│       ├── dashboard/
│       │   └── DashboardFragment.kt    ← collect StateFlow, update UI
│       ├── transaction/
│       │   └── AddTransactionFragment.kt
│       └── chart/
│           └── ChartFragment.kt        ← MPAndroidChart
│
├── utils/
│   ├── DateUtils.kt
│   └── CurrencyUtils.kt
│
└── MainActivity.kt                ← Single Activity, manual DI setup
```

## Data Flow (Unidirectional)

```
User Action
    ↓
Fragment (UI)
    ↓ calls
ViewModel → UseCase → Repository Interface
                            ↓
                     Repository Impl → Room DAO → SQLite
                            ↑
                      Flow<Data> emitted
                            ↑
ViewModel (collect) → StateFlow update
    ↑
Fragment (collect) → UI update
```

## Key Concepts để interview

| Câu hỏi | Trả lời ngắn |
|---------|-------------|
| Tại sao dùng Clean Architecture? | Tách biệt concern, dễ test, scalable |
| StateFlow vs LiveData? | StateFlow Kotlin-native, cần initial value, hot flow |
| Tại sao cần Repository interface? | Dependency Inversion, dễ mock khi test |
| DiffUtil làm gì? | So sánh list cũ/mới, chỉ redraw item thay đổi |
| viewModelScope là gì? | CoroutineScope tự cancel khi ViewModel bị destroy |
| Tại sao _binding = null trong onDestroyView? | Tránh memory leak vì Fragment sống lâu hơn View |
