# היום שלי

אפליקציית אנדרואיד לבדיקת יעדים יומית ולניהול היום.

- **היום** – היעדים של היום (קלוריות, חלבון, אימון, אנגלית...) עם כן/לא או מספר, "בואי נעבור" לשאלון בוקר שאלה אחר שאלה, משימות לפי תאריך (אפשר לדפדף לימים אחרים ולהוסיף להם), וכפתור ירוק "עשיתי" שמסמן דבר שכבר בוצע.
- **הישגים** – תצוגת שבוע: באילו יעדים עמדת, רצפים, ורשימת מה שעשית.
- **יעדים** – הגדרת יעדים: כן/לא או מספר (לפחות/לכל היותר), כל יום / ימים מסוימים / N פעמים בשבוע, ותזכורת בוקר.

- `www/index.html` – כל הממשק (קובץ אחד).
- `android/` – מעטפת Capacitor + הווידג'טים וגשר הנתונים של המשימות.
- `.github/workflows/android.yml` – בונה APK בכל עדכון, ומפרסם אותו ב־Releases.

להתקנה: Releases -> latest -> `MyTasks.apk`.

## חשבון וסנכרון בענן

כפתור "חשבון" בראש המסך: יוצרים חשבון (אימייל + סיסמה), והיעדים, המשימות והיומן נשמרים בענן. אחרי התקנה מחדש או מכשיר אחר, מתחברים וכל הנתונים חוזרים. הנתונים נשמרים גם במכשיר, כך שהאפליקציה עובדת גם בלי אינטרנט ומסתנכרנת כשיש חיבור.

הגדרה חד־פעמית (Firebase, חינמי):
1. ב־[console.firebase.google.com](https://console.firebase.google.com) יוצרים פרויקט.
2. Build -> Authentication -> Get started -> מפעילים **Email/Password**.
3. Build -> Firestore Database -> Create database. בלשונית Rules מדביקים:
   ```
   rules_version = '2';
   service cloud.firestore {
     match /databases/{db}/documents {
       match /users/{uid} {
         allow read, write: if request.auth != null && request.auth.uid == uid;
       }
     }
   }
   ```
4. Project settings -> General -> Your apps -> מוסיפים אפליקציית Web, ומעתיקים `apiKey` ו־`projectId`.
5. ב־`www/index.html` ממלאים אותם בשורה `const FIREBASE = { apiKey: '', projectId: '' };`.
