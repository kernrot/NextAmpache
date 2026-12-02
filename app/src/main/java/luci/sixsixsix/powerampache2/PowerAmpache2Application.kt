package luci.sixsixsix.powerampache2

import android.app.Application
import android.content.Context
import androidx.work.Configuration
import coil.ImageLoader
import coil.ImageLoaderFactory
import dagger.hilt.android.HiltAndroidApp
import luci.sixsixsix.powerampache2.domain.common.Constants
import luci.sixsixsix.powerampache2.domain.utils.ConfigProvider
import javax.inject.Inject

@HiltAndroidApp
class PowerAmpache2Application : Application(), ImageLoaderFactory, Configuration.Provider {

    @Inject
    lateinit var workerFactoryConfiguration: Configuration

    @Inject
    lateinit var imageLoader: ImageLoader

    @Inject
    lateinit var configProvider: ConfigProvider

    private val crashReportHelper = object : CrashReportHelper {
        override fun initialize(application: Application) {
        }
    }

    override fun onCreate() {
        super.onCreate()
        // initialize the default values for the config, new values will be fetched by a network call
        Constants.config = configProvider.defaultPa2Config()
    }

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        crashReportHelper.initialize(this)
    }

    override fun newImageLoader(): ImageLoader = imageLoader

    override val workManagerConfiguration: Configuration
        get() = workerFactoryConfiguration
}
