# Anime App 📱

A modern Android application that fetches and displays anime series using the Jikan API, with full offline support and a beautiful user interface.

## 🎯 Features

### 1. Anime List Page (Home Screen)
- **API Integration**: Fetches popular/top-rated anime from Jikan API
- **Display Fields**:
  - Anime Title (English preferred, fallback to original)
  - Number of Episodes
  - Rating (MyAnimeList score)
  - Poster Image with smooth loading
- **Pagination**: Infinite scrolling with automatic loading
- **Smooth Scrolling**: Optimized RecyclerView performance
- **Refresh**: FloatingActionButton for manual refresh

### 2. Anime Detail Page
- **Video Player**: WebView-based trailer playback with play button
- **Comprehensive Details**:
  - Title (English/Japanese)
  - Plot/Synopsis
  - Genre(s)
  - Studio(s)
  - Number of Episodes
  - Rating (MAL score)
- **Smart Video Handling**:
  - Shows video thumbnail with play button when trailer available
  - Falls back to poster image when no trailer
  - Network-aware playback (shows error message when offline)

### 3. Offline Support & Local Database
- **Room Database**: Complete offline storage of anime data
- **Automatic Caching**: All fetched data stored locally
- **Offline Mode**: Full app functionality without internet
- **Data Sync**: Automatic synchronization when online
- **Smart Fallback**: API → Cache → Error handling flow

### 4. Network Resilience
- **Network Detection**: Real-time connectivity monitoring
- **Graceful Degradation**: App works in all network conditions
- **User Feedback**: Clear Snackbar notifications for different states
- **Error Handling**: Comprehensive error management

## 🏗️ Architecture & Design Patterns

### MVVM Architecture
- **ViewModels**: `AnimeListViewModel` and `AnimeDetailViewModel`
- **StateFlow**: Reactive data handling with `StateFlow<UiState>`
- **Repository Pattern**: `AnimeRepository` as single source of truth
- **Dependency Injection**: Hilt for clean architecture

### Best-in-Class Libraries
- **Retrofit**: API calls with proper configuration
- **Glide**: Image loading with caching
- **Room**: Database operations
- **StateFlow**: Reactive data handling
- **Hilt**: Dependency injection
- **Coroutines**: Asynchronous programming
- **Navigation Component**: Fragment navigation

## 📱 User Experience

### Network States
- **Online Mode**: Fresh data from API, clean interface
- **Offline with Cache**: Shows cached data with "Showing cached data" notification
- **Offline without Cache**: Shows no network SVG with "No network connection" message
- **Video Playback**: Network-aware with "No internet connection - can't play video" message

### UI/UX Features
- **Material Design**: CardView, proper spacing, and elevation
- **Loading States**: Progress bars during data loading
- **Error Handling**: User-friendly error messages
- **Responsive Design**: Proper layout constraints and sizing
- **Smooth Animations**: Optimized scrolling and transitions

## 🔧 Technical Implementation

### API Integration
- **Base URL**: `https://api.jikan.moe/`
- **Endpoints**:
  - Top Anime: `GET /v4/top/anime?page={page}`
  - Anime Detail: `GET /v4/anime/{anime_id}`
- **Pagination**: Automatic page loading with 25 items per page

### Database Schema
- **Entity**: `Anime` with comprehensive fields
- **TypeConverters**: JSON serialization for complex objects
- **Operations**: CRUD operations with proper error handling

### Error Handling
- **API Errors**: Try-catch blocks with fallback to cache
- **Network Errors**: Graceful handling of connectivity issues
- **Database Errors**: Proper error handling in DAO operations
- **UI Errors**: User-friendly error messages and fallback states

## 📁 Project Structure

```
app/src/main/java/com/example/anime/
├── data/
│   ├── api/
│   │   └── JikanApiService.kt
│   ├── database/
│   │   ├── AnimeDao.kt
│   │   ├── AnimeDatabase.kt
│   │   └── Converters.kt
│   ├── model/
│   │   └── Anime.kt
│   └── repository/
│       └── AnimeRepository.kt
├── di/
│   ├── DatabaseModule.kt
│   └── NetworkModule.kt
├── ui/
│   ├── anime_list/
│   │   ├── AnimeListFragment.kt
│   │   ├── AnimeListViewModel.kt
│   │   ├── AnimeListUiState.kt
│   │   └── AnimeAdapter.kt
│   └── anime_detail/
│       ├── AnimeDetailFragment.kt
│       ├── AnimeDetailViewModel.kt
│       └── AnimeDetailUiState.kt
├── utils/
│   └── NetworkUtils.kt
├── MainActivity.kt
└── AnimeApplication.kt
```

## 🚀 Getting Started

### Prerequisites
- Android Studio Arctic Fox or later
- Android SDK 24+ (Android 7.0)
- Kotlin 1.9.10+

### Installation
1. Clone the repository
2. Open in Android Studio
3. Sync Gradle files
4. Build and run the project

### Dependencies
- **Retrofit**: Network API calls
- **Glide**: Image loading and caching
- **Room**: Local database
- **Hilt**: Dependency injection
- **Navigation**: Fragment navigation
- **Coroutines**: Asynchronous programming
- **Material Design**: UI components

## 🔒 Permissions

The app requires the following permissions:
- `INTERNET`: For API calls
- `ACCESS_NETWORK_STATE`: For network connectivity checking
- `ACCESS_WIFI_STATE`: For network state monitoring

## 🎨 UI Components

### Anime List Item
- **CardView**: Material design card with elevation
- **ImageView**: Poster image (80x120dp)
- **TextViews**: Title, episodes, and rating
- **Click Handler**: Navigation to detail page

### Anime Detail Page
- **ScrollView**: Scrollable content layout
- **FrameLayout**: Video/poster container
- **WebView**: Video player for trailers
- **TextViews**: All anime details
- **Play Button**: Custom play button overlay

## 🔄 Data Flow

1. **App Launch**: ViewModel initializes and checks network
2. **Network Available**: Fetches data from API and caches locally
3. **Network Unavailable**: Loads cached data if available
4. **User Interaction**: Navigates to detail page with anime ID
5. **Detail Loading**: Fetches specific anime details (API or cache)
6. **Video Playback**: Network-aware video loading

## 🛠️ Development Features

### Code Quality
- **Human-centric**: Natural, readable code style
- **Clean Architecture**: Well-separated concerns
- **Error Handling**: Comprehensive exception management
- **Performance**: Optimized for smooth user experience

### Testing Considerations
- **Unit Tests**: ViewModel and Repository testing
- **Integration Tests**: API and Database testing
- **UI Tests**: Fragment and navigation testing

## 📊 Performance Optimizations

- **Image Caching**: Glide handles automatic image caching
- **Database Optimization**: Efficient Room queries
- **Memory Management**: Proper WebView cleanup
- **Reactive Programming**: Flow-based data handling
- **Pagination**: Efficient data loading

## 🔮 Future Enhancements

- **Search Functionality**: Search anime by name
- **Favorites**: Save favorite anime
- **Categories**: Filter by genre, year, etc.
- **Dark Mode**: Theme switching
- **Notifications**: New episode alerts
- **Social Features**: Share anime recommendations

## 📄 License

This project is for educational purposes and demonstrates modern Android development practices.

## 🤝 Contributing

Feel free to submit issues and enhancement requests!

---

**Built with ❤️ using modern Android development practices**
