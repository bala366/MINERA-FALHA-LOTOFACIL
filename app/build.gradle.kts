plugins { id("com.android.application") }
android {
 namespace = "br.com.mineradorlf.falhapro"
 compileSdk = 35
 defaultConfig {
   applicationId = "br.com.mineradorlf.falhapro"
   minSdk = 23
   targetSdk = 35
   versionCode = 3
   versionName = "1.2.0"
 }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
