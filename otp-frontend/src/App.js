import React, { useState } from 'react';
import './App.css';

function App() {
  const [email, setEmail] = useState('');
  const [otp, setOtp] = useState('');
  const [step, setStep] = useState(1);
  const [message, setMessage] = useState('');
  const [loading, setLoading] = useState(false);

  const API_BASE_URL = 'http://localhost:5082/api/v1/otp';

  const handleGenerateOtp = async (e) => {
    e.preventDefault();
    setLoading(true);
    setMessage('');

    try {
      const response = await fetch(`${API_BASE_URL}/generate?email=${email}`, {
        method: 'POST',
      });
      const data = await response.json();
      
      if (data.status === 'success') {
        setMessage(data.message);
        setStep(2);
      } else {
        setMessage(data.message || 'Failed to send OTP');
      }
    } catch (error) {
      setMessage('Error connecting to server');
    } finally {
      setLoading(false);
    }
  };

  const handleVerifyOtp = async (e) => {
    e.preventDefault();
    setLoading(true);
    setMessage('');

    try {
      const response = await fetch(`${API_BASE_URL}/verify?email=${email}&otp=${otp}`, {
        method: 'POST',
      });
      const data = await response.json();
      
      setMessage(data.message);
      if (data.status === 'success') {
        setTimeout(() => {
          setStep(1);
          setEmail('');
          setOtp('');
          setMessage('');
        }, 3000);
      }
    } catch (error) {
      setMessage('Error connecting to server');
    } finally {
      setLoading(false);
    }
  };

  const handleReset = () => {
    setStep(1);
    setOtp('');
    setMessage('');
  };

  return (
    <div className="App">
      <div className="container">
        <h1>🔐 OTP Verification</h1>
        
        {step === 1 ? (
          <form onSubmit={handleGenerateOtp}>
            <h2>Enter Your Email</h2>
            <input
              type="email"
              placeholder="your.email@example.com"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
              disabled={loading}
            />
            <button type="submit" disabled={loading}>
              {loading ? 'Sending...' : 'Send OTP'}
            </button>
          </form>
        ) : (
          <form onSubmit={handleVerifyOtp}>
            <h2>Enter OTP</h2>
            <p className="email-display">{email}</p>
            <input
              type="text"
              placeholder="Enter 6-digit OTP"
              value={otp}
              onChange={(e) => setOtp(e.target.value)}
              maxLength="6"
              pattern="\d{6}"
              required
              disabled={loading}
            />
            <button type="submit" disabled={loading}>
              {loading ? 'Verifying...' : 'Verify OTP'}
            </button>
            <button type="button" onClick={handleReset} className="secondary">
              Change Email
            </button>
          </form>
        )}

        {message && (
          <div className={`message ${message.includes('success') ? 'success' : 'error'}`}>
            {message}
          </div>
        )}
      </div>
    </div>
  );
}

export default App;
