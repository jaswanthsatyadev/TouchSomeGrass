📱 APP OVERVIEW
Name: Touch Some Grass
Purpose: Meme-inspired wellness app that limits reels/short-form video usage through aggressive notification spam and encourages outdoor activity
Platform: Android (Kotlin + Jetpack Compose)
Design: Material 3 Expressive + Meme Aesthetic (CRITICAL - This is a key differentiator)
Target API: Min SDK 24, Target SDK 35
🎯 CORE FEATURES
Screen Time Tracking with Roasting
Real-time monitoring of app usage via UsageStatsManager
Track Instagram Reels, Snapchat Spotlight (NOT YouTube by default)
Store daily/weekly/monthly stats in local database (Room)
Calculate screen time reduction since app install
Track total screen time across all apps for ranking system
Usage Limits & Notification Barrage System (NOT Overlay Blocking)
Default 1-hour limit per reels app (Instagram, Snapchat)
When limit reached: Send first notification "Hey, touch some grass and upload an image! 🌱"
If ignored after 30 seconds: Send 2nd notification "Still scrolling? Seriously?"
If ignored after 1 minute: Send 3rd notification "Your ancestors are watching 👀"
If ignored after 2 minutes: Send 4th notification "This is an intervention 💀"
Continue notification barrage every 30 seconds until user completes grass touch
Track "ignored notifications" count as additional shame stat
After photo verification: Grant another 1-hour access
Reset limits daily at midnight
Meme Notifications During Reels Usage
Detect when user is actively scrolling reels (via AccessibilityService)
Send random meme notifications during usage (not on limit, just random roasts)
Examples: "Remember sunlight?", "POV: You've been scrolling for 20 minutes"
Frequency: 1 per 15-20 minutes of active reels usage
Reality Check Notifications
Maximum 2 per day (scheduled at 10am and 4pm)
Not tied to usage, just gentle reminders
Examples: "When was the last time you saw a real bird?", "The sun is out btw"
Ranking & Level System
Initial Rank (Based on Total Daily Screen Time):
6+ hours: Screen Goblin 👹
4-6 hours: Doom Scroller 📱
2-4 hours: Casual Browser 😐
1-2 hours: Grass Curious 🌿
<1 hour: Outside Enjoyer ☀️
Level Progression (Based on Streak):
Level 1: Screen Goblin (Day 0, 6+ hrs screen time)
Level 2: Recovering Goblin (1-7 days streak)
Level 3: Grass Apprentice (8-14 days)
Level 4: Nature Enthusiast (15-30 days)
Level 5: Outdoor Champion (31-60 days)
Level 6: Grass Lord (61+ days)
Demotion System:
Break streak or exceed 3hrs screen time without grass touch = Level down
Shows "You've been demoted to [lower rank]" notification
Gamification System
Daily streak tracking (consecutive days with <1hr reels OR grass touch completed)
Streak breaks if: Screen time >1hr reels AND no grass touch
Achievement badges (First Touch, 7-Day Streak, 50 Touches, etc.)
"Limit violations" stat (times user ignored notification spam)
"Strongest will" stat (lowest violation count)
Stats Dashboard with Before/After Comparison
Screen time today/week/month/all-time
Line chart showing daily trends
Before App vs After App comparison (from install date)
Total grass touches counter
Current streak and level
Time saved visualization
Limit violations counter (shame stat)
Weekly reduction percentage
Home Screen Widget with Shame Messages
Shows today's screen time with judgmental message
Updates every hour with different roasts
Roast intensity matches user preference (Mild/Medium/Savage)
Displays current streak, level, and rank
Shows "limit violated X times today" if applicable
Photo Verification System (ML Kit)
User takes photo of grass/outdoors when prompted
On-device ML Kit verifies photo contains:
Outdoor scene (labels: grass, plant, nature, tree, sky)
Sufficient brightness (not indoor/dark)
Confidence threshold: 0.7+
Success: Grant 1hr extension, save grass touch, maintain/increase streak
Failure: Funny rejection message, retry option
Track successful grass touches in database
🎨 DESIGN SPECIFICATIONS (CRITICAL - Phase 11 Focus)
This is NOT a typical wellness app. Design must balance:
Professional Material 3 guidelines
Playful meme culture vibes
Sarcastic yet caring personality
Color Palette:
Primary: Grass Green #4CAF50 (obvious choice, embrace the meme)
Secondary: Sky Blue #03A9F4 (outdoor vibes)
Accent Pink: #E91E63 (for warnings, violations, shame stats)
Success Green: #8BC34A (achievements, grass touches)
Goblin Purple: #9C27B0 (for Screen Goblin rank)
Background Light: #FAFAFA (clean base)
Background Dark: Forest Green #1B5E20 (dark mode)
Typography:
Headlines: Bold, slightly sarcastic, all-caps for emphasis
Body Text: Friendly, conversational, emoji-heavy
Stats Numbers: Extra large, impossible to ignore
Roast Messages: Medium weight, centered, use emojis liberally
Emoji Strategy (Solves Icon Import Issues):
Use emojis as primary icons: 🌱📱🚶‍♂️💀🌞👹🏆📊
No Material Icons imports needed
Consistent across app
Part of meme aesthetic
Component Style:
Cards: Elevated, rounded corners (20dp), shadows
Buttons: Pill-shaped (100dp radius), bold text
Progress Bars: Thick (12dp height), animated
Badges: Circular or shield-shaped, gradients
Charts: Smooth curves, colorful, annotated with emojis
Animations (Critical for Meme Feel):
Grass growing animation on successful touch
Level up explosion animation
Shame shake animation when limit violated
Confetti for achievements
Screen Goblin character bouncing when rank shown
Tone & Voice Examples:
Button text: "I Promise to Touch Grass" (not "Submit")
Error: "Skill issue. Try again." (not "Error occurred")
Success: "Grass touched. Your ancestors are proud."
Stats: "You ignored us 12 times. Weak."
🏗️ TECHNICAL ARCHITECTURE
Tech Stack:
Kotlin 100%
Jetpack Compose (Material 3)
Hilt (Dependency Injection)
Room Database (local storage)
DataStore (preferences)
WorkManager (background tasks, notification scheduling)
ML Kit Vision (photo verification)
UsageStatsManager (screen time tracking)
AccessibilityService (detect active app, reels scrolling)
Permissions Required:
PACKAGE_USAGE_STATS (critical - screen time tracking)
POST_NOTIFICATIONS (notification barrage)
CAMERA (photo capture)
FOREGROUND_SERVICE (background monitoring)
BIND_ACCESSIBILITY_SERVICE (detect app in foreground)
Key Components:
UsageTrackingService (foreground service monitoring usage)
NotificationBarrageManager (handles notification spam logic)
PhotoVerificationHelper (ML Kit integration)
RankCalculator (determines current rank/level)
WidgetProvider (home screen widget)
StatsRepository (Room + DataStore)
📋 DEVELOPMENT PHASES
PHASE 1: PROJECT SETUP & ARCHITECTURE
Goal: Solid foundation with proper structure
Tasks:
Create Android Studio project (Kotlin, Compose, Min SDK 24, Target SDK 35)
Add dependencies:
Kotlin
// Hilt, Room, DataStore, Compose Navigation, ML Kit Vision, WorkManager
Setup project structure:
/data (database, repositories, models)
/domain (use cases, business logic)
/ui (screens, viewmodels, components, theme)
/service (foreground service, accessibility)
/utils (helpers, constants, emoji resources)
Create Room database entities:
UsageStats (app usage records)
GrassTouch (successful verifications)
UserSettings (preferences)
NotificationLog (track sent notifications)
Setup Hilt modules (DatabaseModule, RepositoryModule, etc.)
Create Navigation graph placeholders
Output: Compilable project, proper architecture, builds successfully
PHASE 2: DATA LAYER - DATABASE & REPOSITORIES
Goal: Data persistence foundation
Tasks:
Define Room entities with proper relationships
Create DAOs for each entity
Implement repositories:
UsageStatsRepository
GrassTouchRepository
SettingsRepository
NotificationRepository
Add DataStore for user preferences
Implement first-install date tracking
Create sample data generators for testing
Write basic query methods (daily stats, weekly totals, etc.)
Output: Data layer complete, repositories tested, sample data working
PHASE 3: USAGE TRACKING SERVICE
Goal: Accurate real-time screen time tracking
Tasks:
Implement UsageStatsManager integration
Create UsageTrackingService (foreground service)
Detect when monitored apps (Instagram, Snapchat) are in foreground
Record usage sessions to Room database (start time, end time)
Calculate real-time usage totals
Implement AccessibilityService to detect active app
Add WorkManager job for daily stats aggregation
Handle service lifecycle properly
Add notification for foreground service
Output: Service tracks screen time accurately, data stored in database
PHASE 4: NOTIFICATION BARRAGE SYSTEM
Goal: Annoy users into touching grass (legally!)
Tasks:
Create NotificationBarrageManager class
Monitor usage limits (1hr default per app)
When limit reached:
Send Notification 1: "Hey, touch some grass and upload image! 🌱"
Schedule Notification 2: 30s later "Still scrolling? Seriously?"
Schedule Notification 3: 1min later "Your ancestors are watching 👀"
Schedule Notification 4: 2min later "This is an intervention 💀"
Continue every 30s until grass touch completed
Track "ignored notification" count in database
Notification actions: "Take Photo" (launches camera), "I'm Weak" (dismiss)
Stop barrage when:
User completes grass touch verification
User closes the monitored app
Daily limit reset (midnight)
Resume barrage if user reopens app without completing task
Output: Effective notification spam that drives users to action without blocking
PHASE 5: PHOTO VERIFICATION WITH ML KIT
Goal: Verify outdoor photos, grant extensions
Tasks:
Integrate ML Kit Vision API
Create camera capture screen (Compose CameraX)
Implement photo preview UI
ML Kit image labeling:
Check for labels: "grass", "plant", "outdoor", "nature", "tree", "sky"
Check brightness level (reject dark indoor photos)
Confidence threshold: 0.7+
Show verification result:
Success: "Grass touched! 🌱 +1hr granted"
Failure: "That's a ceiling bro. Try again. 💀"
On success:
Grant 1hr extension to app limit
Save GrassTouch record to database
Update streak if first touch today
Show success animation
Store photo path (optional - for grass gallery feature)
Output: Working photo verification, accurate outdoor detection, limit extension
PHASE 6: RANKING & LEVEL SYSTEM
Goal: Dynamic ranking based on behavior
Tasks:
Create RankCalculator utility class
Calculate initial rank based on total daily screen time:
6+ hrs → Screen Goblin 👹
4-6 hrs → Doom Scroller 📱
2-4 hrs → Casual Browser 😐
1-2 hrs → Grass Curious 🌿
<1 hr → Outside Enjoyer ☀️
Calculate level based on streak:
Level 1: Screen Goblin (Day 0)
Level 2: Recovering Goblin (1-7 days)
Level 3: Grass Apprentice (8-14 days)
Level 4: Nature Enthusiast (15-30 days)
Level 5: Outdoor Champion (31-60 days)
Level 6: Grass Lord (61+ days)
Implement streak logic:
Continues if: Screen time <1hr OR grass touch completed
Breaks if: Screen time >1hr AND no grass touch
Demotion system:
Level down if streak breaks
Show notification: "Demoted to [rank]"
Level up celebration:
Notification with achievement
Confetti animation in app
Output: Dynamic ranking system, level progression, demotion working
PHASE 7: ADDITIONAL NOTIFICATION TYPES
Goal: Meme notifications and reality checks
Tasks:
Meme Notifications During Reels:
Use AccessibilityService to detect scrolling behavior
Send random roast notification every 15-20 min of active use
Examples: "Remember sunlight?", "POV: 20min scrolling"
Reality Check Notifications:
Schedule 2 per day (10am, 4pm) via WorkManager
Gentle reminders, not tied to usage
Examples: "The sun is out btw", "Real birds exist"
Roast Intensity Customization:
Mild: "Maybe take a break? 😊"
Medium: "Touch grass bro. 💀"
Savage: "Your ancestors would be disappointed"
Store notification history for stats
Output: Multiple notification types working, roast intensity customizable
PHASE 8: SETTINGS & PREFERENCES
Goal: User customization
Tasks:
Settings screen UI (Compose)
Preferences saved to DataStore:
Selected apps to monitor (list with app icons)
Daily limit per app (30min - 3hrs slider)
Roast intensity (Mild/Medium/Savage selector)
Reality check notifications (toggle)
Meme notifications (toggle)
App selection screen:
Show all installed apps with icons
Filter for social media apps
Multi-select with checkboxes
Validate: At least 1 app selected
Apply settings to tracking service dynamically
Reset stats functionality with confirmation dialog:
"Are you sure? This will reset your streak!"
Output: Full settings functionality, preferences persist, changes apply immediately
PHASE 9: STATS DASHBOARD WITH CHARTS
Goal: Beautiful data visualization
Tasks:
Integrate chart library (Vico Charts recommended for Compose)
Stats screen with tabs: Today / Week / Month / All Time
Today Tab:
Total screen time (large number)
Per-app breakdown (bar chart)
Limit violations count
Grass touches today
Week Tab:
Daily screen time line chart (last 7 days)
Total for week
Average per day
Grass touches this week
Month Tab:
Weekly totals bar chart
Monthly total
Trend analysis
All Time Tab:
Total screen time since install
Before vs After comparison:
Average screen time first 7 days after install
Average screen time last 7 days
Percentage reduction
Total grass touches
Longest streak
Fun comparisons:
"You could've walked 23km with that time"
"That's 4 movies on Netflix"
Share stats as image feature
Output: Comprehensive stats with beautiful charts, before/after working
PHASE 10: HOME SCREEN WIDGET
Goal: Persistent shame on home screen
Tasks:
Create widget layout (RemoteViews for compatibility)
WidgetProvider implementation
Widget sizes: Small (2x2), Medium (4x2), Large (4x4)
Widget content:
Today's screen time (large text)
Roast message (changes hourly)
Current rank badge
Streak counter
Limit violations count
Roast message generator:
Based on screen time amount
Based on roast intensity preference
Based on time of day
Examples:
9am, 30min usage: "Good morning! Not bad so far."
2pm, 3hr usage: "3 hours already? Touch grass bro. 💀"
8pm, 6hr usage: "6 HOURS. Your phone is filing for divorce."
Update mechanism:
WorkManager job runs hourly
Updates all widget instances
Widget click action: Opens app to Home screen
Different layouts for different sizes
Output: Working widget, updates hourly, shows shame stats, various sizes
PHAST 11: UI/UX DESIGN & POLISH (CRITICAL PHASE)
Goal: Material 3 Expressive + Meme Aesthetic Implementation
This is where the app becomes visually distinctive and memorable.
Tasks:
Theme Setup:
Implement Material 3 theme in Compose
Typography System:
Define custom type scale
Bold headlines for impact
Emoji integration in text styles
Component Library:
Custom GrassButton (pill-shaped, animated)
Custom StatCard (elevated, emoji icon + big number)
Custom RankBadge (circular with gradient, animated)
Custom RoastMessage (quote-style, centered, emoji accents)
Custom ProgressBar (thick, colorful, animated fill)
Screen Designs (All Screens): A. Home Dashboard: * Large circular rank badge (center, animated) * Screen time today (huge number, emoji 📱) * Streak counter (fire emoji 🔥 + number) * Level progress bar (with next level preview) * Today's roast message (prominent, emoji-heavy) * Quick stat cards (3 cards: Violations, Grass Touches, Time Saved) * Floating Action Button: "Touch Grass Now" (camera) B. Stats Screen: * Tab bar (Today/Week/Month/All) * Beautiful charts with emoji annotations * Before/After comparison card (highlighted) * Scrollable, generous padding * Share stats button (exports as meme-styled image) C. Settings Screen: * Grouped sections (Apps, Limits, Notifications, About) * App selection with icons (visual list) * Sliders with live preview * Roast intensity selector (3 big buttons) * Toggle switches with explanations * Reset button (destructive color) D. Photo Capture Screen: * CameraX preview (full screen) * Circle capture button (green, large) * Preview with overlay: "Verifying..." animation * Success: Grass growing animation * Failure: Shake animation + funny message E. Achievements Screen: * Grid of badge cards (3 columns) * Locked badges (grayscale + lock icon) * Unlocked badges (color, animated) * Progress to next achievement * Level badges prominently displayed
Animations:
Grass growing (Lottie or custom)
Level up confetti explosion
Rank badge rotation/bounce
Stats counter animations (number ticking up)
Chart reveal animations
Shame shake (violation count)
Screen Goblin character animation
Empty States:
No stats yet: "Install some reels apps and start doom scrolling"
No grass touches: "You haven't touched grass. Ever."
No achievements: "Do literally anything to unlock these"
Loading States:
Skeleton screens for charts
Shimmer effect on cards
"Calculating shame..." loading message
Error States:
ML verification failure: Custom UI with retry
Permission denied: Funny explanation screen
Service stopped: "The grass-touching police need permission"
Micro-interactions:
Button press scales down (0.95x)
Cards lift on press (elevation increase)
Haptic feedback on violations
Sound effects (optional, toggleable)
Accessibility:
Content descriptions for emojis
Proper contrast ratios
Touch target sizes (48dp minimum)
Screen reader support
Output: Stunning UI that's professional yet playful, memorable, screenshot-worthy
PHASE 12: ONBOARDING FLOW
Goal: Smooth first-time experience with personality
Tasks:
Detect first launch (DataStore flag)
Onboarding Screen 1 - Welcome:
App logo with grass character
Headline: "Welcome to Touch Some Grass"
Subtext: "The app that judges you for being chronically online"
Button: "I Need This"
Onboarding Screen 2 - How It Works:
3 illustrated steps:
Track your screen time (with roasting)
Get annoyed by notifications
Touch grass to unlock more scrolling
Button: "I Accept My Fate"
Onboarding Screen 3 - Permissions:
List of required permissions with funny explanations:
Usage Stats: "To judge your screen time"
Notifications: "To annoy you into going outside"
Camera: "To verify you actually touched grass"
Accessibility: "To detect your doom scrolling"
Grant buttons for each
Guide to system settings for each permission
Onboarding Screen 4 - Setup:
Select apps to monitor (Instagram, Snapchat pre-checked)
Set initial limit (slider: 30min-3hrs, default 1hr)
Choose roast intensity (3 big buttons)
Button: "Let's Go Touch Grass"
Success Screen:
"You're all set! Now go outside."
Shows initial rank (probably Screen Goblin)
Button: "Start Judging Me"
Mark onboarding complete in DataStore
Output: Clear onboarding, all permissions granted, app configured, user understands concept
PHASE 13: ACHIEVEMENTS SYSTEM
Goal: Unlock badges for milestones
Tasks:
Define achievement list:
First Touch: Touch grass for the first time
Weekend Warrior: Touch grass on Saturday AND Sunday
Week Streak: 7-day streak
Month Streak: 30-day streak
Grass Lord: 61-day streak
Reformed Goblin: Go from 6hrs to <2hrs daily
50 Touches: Complete 50 grass touches
No Violations: Complete a week with 0 limit violations
Early Bird: Touch grass before 8am
Night Owl: Maintain streak for 30 days
Achievement detection logic in repository
Unlock notification when achieved
Display in Achievements screen
Share achievement as image (with funny certificate design)
Output: 10+ achievements, unlock logic working, shareable
PHASE 14: TESTING & BUG FIXES
Goal: Stable, reliable app
Tasks:
Test on multiple devices (various Android versions)
Test permission flows (grant, deny, revoke)
Test notification delivery (do they arrive?)
Test notification barrage (does it stop when it should?)
Test ML verification (various photos - grass, ceiling, dark room)
Test widget updates (hourly refresh)
Test ranking logic (demotion, promotion)
Test streak calculation (midnight rollover)
Test settings persistence (changes saved?)
Test background service (doesn't get killed?)
Performance testing (battery drain, memory usage)
Edge cases:
User uninstalls monitored app
User clears app data
User changes time zone
Device reboot
Fix all crashes and ANRs
Optimize database queries
Reduce battery consumption
Output: Stable app, no critical bugs, ready for beta testing
PHASE 15: PLAY STORE PREPARATION
Goal: Launch-ready assets
Tasks:
App Icon:
Design grass character/mascot
512x512px adaptive icon
Foreground: Grass character
Background: Green gradient
Feature Graphic (1024x500px):
App name + mascot
Tagline: "The app that judges your screen time"
Screenshots (8 required):
Home screen showing rank
Stats dashboard with charts
Widget on home screen
Photo verification success
Achievements grid
Settings screen
Notification example (mock)
Before/After comparison
Demo Video (30 seconds):
Show app in action
Notification barrage
Photo verification
Stats reveal
Play Store Description:
Short description (80 chars): "Touch grass or get roasted. A meme wellness app."
Long description (4000 chars):
What it does
Features list
How it works
Why users need it
Call to action
Privacy Policy:
Required by Google
Host on GitHub Pages
State: No data collected, all local, no internet needed
Build Release APK/AAB:
Sign with release keystore
Enable minification
Test release build thoroughly
Content Rating:
Complete questionnaire (should be Everyone)
Pricing: Free
Output: Complete Play Store submission package, ready to upload