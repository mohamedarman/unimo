package unimo.core

import android.app.Application
import unimo.data.database.UnimoDatabase
import unimo.data.repository.AccountRepository
import unimo.data.repository.FileRepository
import unimo.data.cache.TokenStore
import unimo.core.di.provideAppContainer

// Application class that initializes the dependency container
// and manages the app lifecycle
class UnimoApplication : Application() {

    private var database: UnimoDatabase? = null
    private var accountRepository: AccountRepository? = null
    private var fileRepository: FileRepository? = null
    private var tokenStore: TokenStore? = null

    override fun onCreate() {
        super.onCreate()

        // Initialize database
        database = UnimoDatabase.getInstance(this)

        // Initialize token store (Keystore-backed)
        tokenStore = TokenStore(this)

        // Initialize repositories
        accountRepository = AccountRepository(database!!, tokenStore!!)
        fileRepository = FileRepository(database!!)

        // Set up the application container - this makes AppContainer available
        // across the entire app via provideAppContainer()
        provideAppContainer(
            AppContainer(
                cloudProvider = GoogleDriveProvider(),  // will be replaced with real instance
                accountRepository = accountRepository!!,
                fileRepository = fileRepository!!,
                tokenStore = tokenStore!!
            )
        )
    }

    fun getDatabase(): UnimoDatabase {
        return database!!
    }

    fun getAccountRepository(): AccountRepository {
        return accountRepository!!
    }

    fun getFileRepository(): FileRepository {
        return fileRepository!!
    }
}