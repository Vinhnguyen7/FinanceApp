📌 Overview

A personal finance management Android application that helps users track income and expenses, manage transactions, and visualize financial data effectively.

This project focuses on clean architecture design, reactive data handling, and performance optimization for real-world usage.

✨ Features
Add, edit, and delete income/expense transactions
Categorize transactions (Food, Shopping, Transport, etc.)
View transaction history with dynamic list
Visualize financial data using charts
Real-time UI updates when data changes
🧰 Tech Stack
Language: Kotlin
Architecture: MVVM + Clean Architecture
Asynchronous: Coroutines, StateFlow
Database: Room Database
UI: RecyclerView, ViewBinding, Material Design
Chart: MPAndroidChart
Navigation: Navigation Component
Version Control: Git
🧠 Architecture

The project follows Clean Architecture with 3 main layers:

UI Layer (Activity/Fragment)
↓
ViewModel (State management - StateFlow)
↓
Domain Layer (Business logic)
↓
Repository
↙       ↘
Room DB    (Future: API)
Data Flow:
UI interacts with ViewModel
ViewModel exposes state using StateFlow
Repository handles data operations
Room Database persists data locally
⚙️ Key Implementations
🔄 Reactive State Management
Used StateFlow to manage UI state
Ensures UI always reflects the latest data
Handles configuration changes efficiently
⚡ Concurrency Handling
Applied Kotlin Coroutines for background operations
Prevented race conditions when multiple database operations occur
Ensured data consistency in concurrent scenarios
📊 Data Visualization
Integrated MPAndroidChart to display financial insights
Implemented dynamic updates when data changes
🚀 Performance Optimization
Optimized UI updates for frequent data changes
Efficient list rendering using RecyclerView
Reduced unnecessary recomposition and UI lag
📷 Screenshots

(Add your app screenshots here)

🚧 Future Improvements
Add user authentication (Firebase)
Sync data with cloud
Implement Dependency Injection (Hilt)
Add dark mode
Migrate UI to Jetpack Compose
📥 Installation
git clone https://github.com/Vinhnguyen7/FinanceApp

Open with Android Studio and run on emulator or device.

🙋‍♂️ Author

Nguyen The Vinh

GitHub: https://github.com/Vinhnguyen7
