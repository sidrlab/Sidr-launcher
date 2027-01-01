package com.sidr.launcher.di

import android.content.Context
import com.sidr.launcher.core.common.di.ApplicationScope
import com.sidr.launcher.data.hiddenscreen.hiddenScreen
import com.sidr.launcher.domain.hiddenscreen.HiddenScreen
import com.sidr.launcher.domain.security.SecureSecretStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object HiddenScreenModule {

    @Provides
    @Singleton
    fun provideHiddenScreen(
        @ApplicationContext context: Context,
        secrets: SecureSecretStore,
        @ApplicationScope scope: CoroutineScope,
    ): HiddenScreen = hiddenScreen(context, secrets, scope)
}
