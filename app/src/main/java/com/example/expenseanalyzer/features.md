# 🤖 Google Gemini AI Setup Guide (FREE!)

## Why Gemini Instead of OpenAI?

✅ **FREE Tier**: 15 requests per minute, 1500 requests per day  
✅ **No Credit Card Required**: Get started immediately  
✅ **Powerful AI**: Google's latest Gemini 1.5 Flash model  
✅ **Indian Context**: Better understanding of Indian finance

## Step 1: Get Your FREE Gemini API Key

### 1.1 Go to Google AI Studio
1. Visit [Google AI Studio](https://aistudio.google.com/)
2. Click **"Get API key"** in the top right
3. Sign in with your Google account

### 1.2 Create API Key
1. Click **"Create API key"**
2. Select **"Create API key in new project"** (recommended)
3. **Copy the API key** immediately - store it safely!

### 1.3 No Billing Required!
Unlike OpenAI, Gemini's free tier doesn't require a credit card. You get:
- **15 requests per minute**
- **1500 requests per day**
- **Perfect for personal expense tracking!**

## Step 2: Add API Key to Your App

### 2.1 Open gradle.properties
1. In Android Studio, find `gradle.properties` in your project root
2. Replace the line:
   ```properties
   GEMINI_API_KEY=your-gemini-api-key-here
   ```

   With your actual key:
   ```properties
   GEMINI_API_KEY=AIzaSyBfJ_7EFM3evLOAg7BYugdXMA7ja0Wp9eU
   ```

### 2.2 Sync Project
1. Click **"Sync Now"** in Android Studio
2. **Clean and Rebuild** your project

## Step 3: Test the Integration

### 3.1 Run Your App
1. **Build and run** the app
2. **Login/signup** with any email
3. **Add some expenses**:
    - Rent: ₹8000
    - Food: ₹3000
    - Shopping: ₹2000
    - Misc: ₹1000
4. **Go to Analysis** screen
5. **Wait for Gemini recommendations**

### 3.2 Expected Results
You should see personalized recommendations like:

```
🤖 Gemini AI Analysis for: user@email.com (Student)

🏠 Your rent at ₹8000 (57%) is quite high for a student budget
🍽️ Food expenses at ₹3000 (21%) are reasonable - continue home cooking
🛒 Shopping at ₹2000 (14%) - consider creating monthly shopping lists
💡 As a student, try to reduce rent by finding shared accommodation
🎓 Look for student discounts on food and transportation
📚 Consider freelance work or part-time jobs for extra income
```

## Step 4: Check Logs

In Android Studio Logcat, look for:
```
AIRecommendation: Generating Gemini AI recommendations for X expenses
AIRecommendation: API Key status: Present (AIzaSyD12...)
AIRecommendation: Making API request to Gemini
AIRecommendation: Gemini AI recommendation generated successfully
```

## 🚨 Troubleshooting

### Problem: "API key not configured"
**Solution**: Make sure you added the key to `gradle.properties` and synced the project

### Problem: "API request failed: 403"
**Solution**:
1. Check your API key is correct
2. Make sure you copied the full key
3. Verify the key is enabled in Google AI Studio

### Problem: "API request failed: 429"
**Solution**: You've hit the rate limit (15/minute). Wait a minute and try again.

### Problem: Still showing fallback recommendations
**Solution**:
1. Check Android Studio logs for error messages
2. Verify internet connection
3. Try the direct API key method below

## 🔧 Alternative: Direct API Key Method

If BuildConfig isn't working, temporarily use direct method:

In `AIRecommendationService.kt`, replace:
```kotlin
private val apiKey = BuildConfig.GEMINI_API_KEY
```

With:
```kotlin
private val apiKey = "AIzaSyD1234567890abcdef1234567890abcdef12"  // Your actual key
```

## 📊 Free Tier Limits

- **15 requests per minute** (perfect for testing)
- **1500 requests per day** (enough for 100+ users daily)
- **No expiration** - free forever!
- **No credit card required**

## 🎉 Benefits Over OpenAI

1. **Completely FREE** - no billing setup needed
2. **Better for Indian context** - understands rupees, Indian lifestyle
3. **Latest AI model** - Gemini 1.5 Flash is very capable
4. **Google integration** - reliable and fast
5. **Higher rate limits** than OpenAI free tier

## 🚀 You're Done!

Your expense analyzer now uses Google's powerful Gemini AI for FREE! Users will get intelligent, personalized financial recommendations without any cost to you.

**Happy coding!** 🎉