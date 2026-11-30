package au.edu.jcu.cp3406.lexiskill

import android.app.Application
import au.edu.jcu.cp3406.lexiskill.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class LexiSkillApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@LexiSkillApp)
            modules(appModule)
        }
    }
}