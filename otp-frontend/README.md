# OTP Frontend - React Application

React frontend for the Secure OTP Service.

## 🚀 Quick Start

### Prerequisites
- Node.js 14+ installed
- Spring Boot backend running on `http://localhost:5082`

### Installation & Run

1. **Install dependencies:**
```bash
npm install
```

2. **Start the development server:**
```bash
npm start
```

The app will open at `http://localhost:3000`

## 📋 Features

- ✉️ Email input for OTP generation
- 🔢 6-digit OTP verification
- ⚡ Real-time API integration with Spring Boot backend
- 🎨 Modern, responsive UI
- ✅ Form validation
- 🔄 Loading states
- 📱 Mobile-friendly design

## 🔧 Configuration

The app connects to the backend at `http://localhost:5082/api/v1/otp`

To change the API URL, edit `API_BASE_URL` in `src/App.js`

## 🏗️ Build for Production

```bash
npm run build
```

Creates optimized production build in the `build/` folder.

## 📡 API Integration

- **Generate OTP:** `POST /api/v1/otp/generate?email={email}`
- **Verify OTP:** `POST /api/v1/otp/verify?email={email}&otp={otp}`

## 🎯 Usage Flow

1. Enter your email address
2. Click "Send OTP"
3. Check your email for the 6-digit code
4. Enter the OTP code
5. Click "Verify OTP"
6. Success! ✅

## 🛠️ Tech Stack

- React 18
- CSS3 (Gradient UI)
- Fetch API for HTTP requests
