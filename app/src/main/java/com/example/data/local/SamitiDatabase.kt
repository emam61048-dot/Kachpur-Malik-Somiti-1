package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(
  entities = [MemberEntity::class, PaymentEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class SamitiDatabase : RoomDatabase() {
  abstract fun memberDao(): MemberDao
  abstract fun paymentDao(): PaymentDao

  companion object {
    @Volatile private var instance: SamitiDatabase? = null

    val INITIAL_MEMBERS = listOf(
      MemberEntity("101", "আব্দুল করিম", "01711223344", "দোকান-০১", "সভাপতি", 1L),
      MemberEntity("102", "মোঃ রহিম উল্লাহ", "01811998877", "দোকান-০২", "সাধারণ সম্পাদক", 2L),
      MemberEntity("103", "আলহাজ্ব জসীম উদ্দিন", "01911445566", "দোকান-০৩", "ক্যাশিয়ার", 3L),
      MemberEntity("104", "কামাল হোসেন", "01511223344", "দোকান-০৪", "সদস্য", 4L),
      MemberEntity("105", "শাহ আলম", "01611887766", "দোকান-০৫", "সদস্য", 5L),
    )

    fun getInstance(context: Context): SamitiDatabase {
      return instance ?: synchronized(this) {
        instance ?: Room.databaseBuilder(
          context.applicationContext,
          SamitiDatabase::class.java,
          "kanchpur_samiti.db",
        )
          .addCallback(
            object : Callback() {
              override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                  getInstance(context).memberDao().upsertMembers(INITIAL_MEMBERS)
                }
              }
            }
          )
          .build()
          .also { instance = it }
      }
    }
  }
}
