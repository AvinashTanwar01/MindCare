    MindCareApp_DoctorPlus_Firebase

This project is Firebase-ready. Follow these steps to connect and run:

1. Open Android Studio -> Open project 'MindCareApp_DoctorPlus_Firebase'
2. Create a Firebase project at https://console.firebase.google.com/
3. In Firebase, add an Android app with package name: com.example.mindcareapp
4. Download the generated google-services.json and place it in the app/ folder
5. In project root, add your OpenAI key to gradle.properties if you want OpenAI replies:
   OPENAI_API_KEY=sk-...
6. Sync Gradle and Run the app. Use Sign up -> create account -> Consult a Doctor -> Chat

Notes:
- Realtime database: Doctors should be added under 'doctors' node. Example doctor entry:
  {
    "id": "doc1",
    "name": "Dr. A",
    "specialty": "Psychiatrist",
    "experience": "10 years",
    "contact": "+1-555-1234"
  }
- Chats are stored at 'chats/{docId}/{userId}/'
