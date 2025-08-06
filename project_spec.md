# StockScope - Project Specification

## App Overview

### Description
StockScope is a stock tracking mobile application. The app pulls data from financial APIs to display pre-selected popular tickers, highlight the stock that has made the biggest profit gain for the current trading day, and allows users to enter in a ticker in the search bar to see it's live stats. 

### App Evaluation

**Mobile:** 5/5 - Stock prices change constantly, making mobile access essential for timely investment decisions.

**Story:** 4/5 - "Never miss market opportunities" - provides precise, up-to-date stock information for better investment decisions.

**Market:** 4/5 - Appeals to both beginners and experienced investors due it's simplicity. 

**Habit:** 5/5 - Stock traders constantly monitor markets. This app has a high addiction potential during trading hours.

**Scope:** 4/5 - Well-defined scope using financial APIs to display stock info, trending features manageable, clear progression from basic to advanced features.

**Overall Score:** 22/25

## App Spec

### User Features

#### Required Features (MVP)
- **Display Pre-selected Tickers**: Show current stock prices for a curated list of popular stocks (Apple, Google, Tesla, Amazon, etc.)
- **Daily Top Gainer**: Automatically identify and prominently display the stock with the biggest percentage gain for the current day
- **Basic Stock Information**: Display essential data including current price, daily change amount, and percentage change
- **Search Functionality**: Allow users to search for desired tickers

#### Optional Features (Nice to Have)
- **Historical Charts**: Display basic price charts showing stock performance over time (1 day, 1 week, 1 month)
- **Dark Mode**: Alternative UI theme for better viewing in low-light conditions

### API Selection
Twelve Data API
FinnHub API
**Purpose**: Real-time stock market data
**Information Used**:
- Current stock prices
- Daily price changes and percentage changes
- Company information and stock symbols

### User Interaction

#### Information from APIs and User Interactions:

**Current Stock Prices**
- **User sees**: Stock prices displayed on main screen
- **User interaction**: Scroll through full list of pre-selected tickers

- **User interaction**: User can enter any ticker into search bar to see the live stats of that ticker

**Daily Top Gainer**
- **User sees**: Highlighted top performing stock at top of screen

**Stock Details**
- **User sees**: Price, change amount, percentage change

## Technical Considerations

### User Experience
- Loading indicators for API calls
- Error handling for network issues or API failures

### Performance
- Optimize for smooth scrolling in stock lists

## Future Enhancements
- Push notifications 
- User selected custom watchlist

## Two gifs of build
-Recycler View Feature

<img src='https://i.imgur.com/4UirHMB.gif' title='Video Demo' width='' alt='Video Demo' width="500" height="600" />

-Trending Stock Feature

<img src='https://i.imgur.com/OnQGcCs.gif' title='Video Demo' width='' alt='Video Demo' />

