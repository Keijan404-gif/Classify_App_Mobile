package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(
    entities = [
        ScheduleItemEntity::class,
        DayPrepEntity::class,
        GradeEntity::class,
        ExamEntity::class,
        AcademicEventEntity::class,
        AttendanceEntity::class,
        TaskEntity::class,
        SubtaskEntity::class,
        ExtracurricularEntity::class,
        FinanceTxEntity::class,
        CashDueEntity::class,
        SavingsGoalEntity::class,
        EBookEntity::class,
        StudyNoteEntity::class,
        FlashcardEntity::class,
        UserAccountEntity::class,
        StickyNoteEntity::class,
        GroupSubmissionEntity::class,
        PeriodicElementEntity::class,
        FeedbackEntity::class,
    ],
    version = 10,
    exportSchema = false,
)
abstract class StudentDatabase : RoomDatabase() {
    abstract fun studentDao(): StudentDao

    companion object {
        @Volatile
        private var INSTANCE: StudentDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `user_accounts` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `fullName` TEXT NOT NULL,
                        `email` TEXT NOT NULL,
                        `passwordHash` TEXT NOT NULL,
                        `createdAtDateKey` TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_user_accounts_email` ON `user_accounts` (`email`)"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `sticky_notes` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `content` TEXT NOT NULL,
                        `colorTone` TEXT NOT NULL,
                        `sortOrder` INTEGER NOT NULL,
                        `updatedAtKey` TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `group_submissions` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `subject` TEXT NOT NULL,
                        `taskTitle` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `groupName` TEXT NOT NULL,
                        `members` TEXT NOT NULL,
                        `dueDateKey` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `submissionNote` TEXT NOT NULL,
                        `updatedAtKey` TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_group_submissions_subject` ON `group_submissions` (`subject`)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `periodic_elements` (
                        `atomicNumber` INTEGER NOT NULL PRIMARY KEY,
                        `symbol` TEXT NOT NULL,
                        `nameId` TEXT NOT NULL,
                        `nameEn` TEXT NOT NULL,
                        `atomicMass` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `groupNum` INTEGER NOT NULL,
                        `periodNum` INTEGER NOT NULL,
                        `notes` TEXT NOT NULL,
                        `isCustom` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `user_accounts` ADD COLUMN `studentClass` TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `user_feedback` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `authorName` TEXT NOT NULL,
                        `authorEmail` TEXT NOT NULL,
                        `studentClass` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `rating` INTEGER NOT NULL,
                        `message` TEXT NOT NULL,
                        `isValidated` INTEGER NOT NULL,
                        `createdDateKey` TEXT NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `extracurriculars` ADD COLUMN `dateKey` TEXT")
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `finance_transactions` ADD COLUMN `sourceId` TEXT")
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_finance_transactions_sourceId` ON `finance_transactions` (`sourceId`)"
                )
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `day_prep` ADD COLUMN `sourceId` TEXT")
            }
        }

        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `tasks` ADD COLUMN `remoteAssignmentId` TEXT")
                db.execSQL("ALTER TABLE `tasks` ADD COLUMN `submissionAnswer` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `tasks` ADD COLUMN `groupName` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `tasks` ADD COLUMN `teacherScore` REAL")
                db.execSQL("ALTER TABLE `tasks` ADD COLUMN `assignmentMaxScore` REAL")
                db.execSQL("ALTER TABLE `tasks` ADD COLUMN `teacherFeedback` TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `tasks` ADD COLUMN `representativeName` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `tasks` ADD COLUMN `submittedByCurrentUser` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `tasks` ADD COLUMN `allowResubmission` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `tasks` ADD COLUMN `submissionSubmittedAt` TEXT")
            }
        }

        fun getInstance(context: Context): StudentDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    StudentDatabase::class.java,
                    "student_hub_database",
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10)
                    .addCallback(SeedCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        fun defaultPeriodicElements(): List<PeriodicElementEntity> = listOf(
            PeriodicElementEntity(1, "H", "Hidrogen", "Hydrogen", "1.008", "Nonlogam", 1, 1, "Unsur paling ringan dan penyusun utama air (H₂O)."),
            PeriodicElementEntity(2, "He", "Helium", "Helium", "4.003", "Gas Mulia", 18, 1, "Gas mulia stabil dengan 2 elektron valensi."),
            PeriodicElementEntity(3, "Li", "Litium", "Lithium", "6.941", "Logam Alkali", 1, 2, "Logam alkali ringan untuk baterai isi ulang."),
            PeriodicElementEntity(4, "Be", "Berilium", "Beryllium", "9.012", "Alkali Tanah", 2, 2, "Logam alkali tanah ringan berstruktur kuat."),
            PeriodicElementEntity(5, "B", "Boron", "Boron", "10.81", "Metaloid", 13, 2, "Metaloid penting untuk kaca borosilikat dan semikonduktor."),
            PeriodicElementEntity(6, "C", "Karbon", "Carbon", "12.01", "Nonlogam", 14, 2, "Tulang punggung senyawa organik dengan 4 ikatan kovalen."),
            PeriodicElementEntity(7, "N", "Nitrogen", "Nitrogen", "14.01", "Nonlogam", 15, 2, "Menyusun sekitar 78% atmosfer bumi."),
            PeriodicElementEntity(8, "O", "Oksigen", "Oxygen", "16.00", "Nonlogam", 16, 2, "Dibutuhkan untuk respirasi sel dan pembakaran."),
            PeriodicElementEntity(9, "F", "Fluorin", "Fluorine", "19.00", "Halogen", 17, 2, "Unsur dengan elektronegativitas tertinggi."),
            PeriodicElementEntity(10, "Ne", "Neon", "Neon", "20.18", "Gas Mulia", 18, 2, "Digunakan dalam lampu neon berwarna jingga kemerahan."),
            PeriodicElementEntity(11, "Na", "Natrium", "Sodium", "22.99", "Logam Alkali", 1, 3, "Membentuk garam dapur NaCl bersama Cl."),
            PeriodicElementEntity(12, "Mg", "Magnesium", "Magnesium", "24.31", "Alkali Tanah", 2, 3, "Atom pusat pada molekul klorofil."),
            PeriodicElementEntity(13, "Al", "Aluminium", "Aluminum", "26.98", "Logam", 13, 3, "Logam ringan tahan karat yang banyak dipakai di industri."),
            PeriodicElementEntity(14, "Si", "Silikon", "Silicon", "28.09", "Metaloid", 14, 3, "Semikonduktor utama komponen elektronik."),
            PeriodicElementEntity(15, "P", "Fosfor", "Phosphorus", "30.97", "Nonlogam", 15, 3, "Komponen ATP dan tulang belakang DNA."),
            PeriodicElementEntity(16, "S", "Belerang", "Sulfur", "32.07", "Nonlogam", 16, 3, "Nonlogam kuning pembentuk asam sulfat (H₂SO₄)."),
            PeriodicElementEntity(17, "Cl", "Klorin", "Chlorine", "35.45", "Halogen", 17, 3, "Halogen pembentuk garam dapur dan disinfektan air."),
            PeriodicElementEntity(18, "Ar", "Argon", "Argon", "39.95", "Gas Mulia", 18, 3, "Gas mulia terbanyak ketiga di atmosfer bumi."),
            PeriodicElementEntity(19, "K", "Kalium", "Potassium", "39.10", "Logam Alkali", 1, 4, "Elektrolit penting bagi fungsi saraf dan otot."),
            PeriodicElementEntity(20, "Ca", "Kalsium", "Calcium", "40.08", "Alkali Tanah", 2, 4, "Mineral utama penyusun tulang dan gigi."),
            PeriodicElementEntity(21, "Sc", "Skandium", "Scandium", "44.96", "Logam Transisi", 3, 4, "Logam transisi pertama pada periode ke-4."),
            PeriodicElementEntity(22, "Ti", "Titanium", "Titanium", "47.87", "Logam Transisi", 4, 4, "Kuat, ringan, dan sangat tahan korosi."),
            PeriodicElementEntity(23, "V", "Vanadium", "Vanadium", "50.94", "Logam Transisi", 5, 4, "Campuran baja berkekuatan tinggi."),
            PeriodicElementEntity(24, "Cr", "Kromium", "Chromium", "52.00", "Logam Transisi", 6, 4, "Memberi kilap tahan karat pada baja stainless."),
            PeriodicElementEntity(25, "Mn", "Mangan", "Manganese", "54.94", "Logam Transisi", 7, 4, "Berperan dalam produksi baja dan enzim fotosintesis."),
            PeriodicElementEntity(26, "Fe", "Besi", "Iron", "55.85", "Logam Transisi", 8, 4, "Mengikat oksigen dalam hemoglobin darah."),
            PeriodicElementEntity(27, "Co", "Kobalt", "Cobalt", "58.93", "Logam Transisi", 9, 4, "Digunakan pada baterai lithium-ion dan pigmen biru."),
            PeriodicElementEntity(28, "Ni", "Nikel", "Nickel", "58.69", "Logam Transisi", 10, 4, "Logam feromagnetik tahan oksidasi."),
            PeriodicElementEntity(29, "Cu", "Tembaga", "Copper", "63.55", "Logam Transisi", 11, 4, "Konduktor listrik berwarna kemerahan."),
            PeriodicElementEntity(30, "Zn", "Seng", "Zinc", "65.38", "Logam Transisi", 12, 4, "Pelapis anti karat (galvanisasi) pada besi."),
            PeriodicElementEntity(31, "Ga", "Galium", "Gallium", "69.72", "Logam", 13, 4, "Meleleh di telapak tangan (titik leleh ~29.8°C)."),
            PeriodicElementEntity(32, "Ge", "Germanium", "Germanium", "72.63", "Metaloid", 14, 4, "Semikonduktor untuk serat optik dan transistor."),
            PeriodicElementEntity(33, "As", "Arsenik", "Arsenic", "74.92", "Metaloid", 15, 4, "Metaloid yang digunakan dalam semikonduktor GaAs."),
            PeriodicElementEntity(34, "Se", "Selenium", "Selenium", "78.97", "Nonlogam", 16, 4, "Nonlogam fotokonduktif untuk sel surya."),
            PeriodicElementEntity(35, "Br", "Bromin", "Bromine", "79.90", "Halogen", 17, 4, "Satu-satunya nonlogam berbentuk cair pada suhu ruang."),
            PeriodicElementEntity(36, "Kr", "Kripton", "Krypton", "83.80", "Gas Mulia", 18, 4, "Digunakan pada lampu kilat fotografi berkecepatan tinggi."),
            PeriodicElementEntity(37, "Rb", "Rubidium", "Rubidium", "85.47", "Logam Alkali", 1, 5, "Logam alkali sangat reaktif untuk jam atom."),
            PeriodicElementEntity(38, "Sr", "Stronsium", "Strontium", "87.62", "Alkali Tanah", 2, 5, "Menghasilkan nyala merah terang pada kembang api."),
            PeriodicElementEntity(39, "Y", "Itrium", "Yttrium", "88.91", "Logam Transisi", 3, 5, "Digunakan dalam phosphor LED putih dan laser YAG."),
            PeriodicElementEntity(40, "Zr", "Zirkonium", "Zirconium", "91.22", "Logam Transisi", 4, 5, "Tahan panas ekstrem untuk pelapis reaktor nuklir."),
            PeriodicElementEntity(41, "Nb", "Niobium", "Niobium", "92.91", "Logam Transisi", 5, 5, "Logam superkonduktor untuk magnet MRI."),
            PeriodicElementEntity(42, "Mo", "Molibdenum", "Molybdenum", "95.95", "Logam Transisi", 6, 5, "Titik leleh sangat tinggi dan kofaktor enzim biologis."),
            PeriodicElementEntity(43, "Tc", "Teknesium", "Technetium", "(98)", "Logam Transisi", 7, 5, "Unsur buatan pertama, dipakai dalam pencitraan medis."),
            PeriodicElementEntity(44, "Ru", "Rutenium", "Ruthenium", "101.1", "Logam Transisi", 8, 5, "Katalis penting dalam reaksi kimia organik."),
            PeriodicElementEntity(45, "Rh", "Rodium", "Rhodium", "102.9", "Logam Transisi", 9, 5, "Logam mulia langka untuk konverter katalitik."),
            PeriodicElementEntity(46, "Pd", "Paladium", "Palladium", "106.4", "Logam Transisi", 10, 5, "Mampu menyerap gas hidrogen dalam jumlah besar."),
            PeriodicElementEntity(47, "Ag", "Perak", "Silver", "107.9", "Logam Transisi", 11, 5, "Konduktor listrik dan panas terbaik di antara semua logam."),
            PeriodicElementEntity(48, "Cd", "Kadmium", "Cadmium", "112.4", "Logam Transisi", 12, 5, "Digunakan pada baterai NiCd dan pigmen kuning."),
            PeriodicElementEntity(49, "In", "Indium", "Indium", "114.8", "Logam", 13, 5, "Membentuk lapisan konduktif transparan layar sentuh (ITO)."),
            PeriodicElementEntity(50, "Sn", "Timah", "Tin", "118.7", "Logam", 14, 5, "Bahan utama solder elektronik bersama tembaga/perak."),
            PeriodicElementEntity(51, "Sb", "Antimon", "Antimony", "121.8", "Metaloid", 15, 5, "Metaloid untuk bahan tahan api dan paduan baterai."),
            PeriodicElementEntity(52, "Te", "Telurium", "Tellurium", "127.6", "Metaloid", 16, 5, "Dipakai pada panel surya CdTe."),
            PeriodicElementEntity(53, "I", "Iodin", "Iodine", "126.9", "Halogen", 17, 5, "Penting untuk hormon tiroid dan antiseptik."),
            PeriodicElementEntity(54, "Xe", "Xenon", "Xenon", "131.3", "Gas Mulia", 18, 5, "Dipakai sebagai propelan pendorong ion satelit."),
            PeriodicElementEntity(55, "Cs", "Sesium", "Caesium", "132.9", "Logam Alkali", 1, 6, "Standar definisi detik pada jam atom."),
            PeriodicElementEntity(56, "Ba", "Barium", "Barium", "137.3", "Alkali Tanah", 2, 6, "Dipakai pada pencitraan radiografi saluran cerna."),
            PeriodicElementEntity(57, "La", "Lantanum", "Lanthanum", "138.9", "Lantanida", 3, 6, "Unsur awal deret Lantanida, dipakai pada lensa kamera."),
            PeriodicElementEntity(58, "Ce", "Serium", "Cerium", "140.1", "Lantanida", 4, 6, "Lantanida paling melimpah di kerak bumi."),
            PeriodicElementEntity(59, "Pr", "Praseodimium", "Praseodymium", "140.9", "Lantanida", 5, 6, "Memberi warna kuning pada kaca pelindung las."),
            PeriodicElementEntity(60, "Nd", "Neodimium", "Neodymium", "144.2", "Lantanida", 6, 6, "Bahan magnet permanen terkuat (NdFeB)."),
            PeriodicElementEntity(61, "Pm", "Prometium", "Promethium", "(145)", "Lantanida", 7, 6, "Satu-satunya lantanida yang sepenuhnya radioaktif."),
            PeriodicElementEntity(62, "Sm", "Samarium", "Samarium", "150.4", "Lantanida", 8, 6, "Dipakai pada magnet tahan suhu tinggi."),
            PeriodicElementEntity(63, "Eu", "Europium", "Europium", "152.0", "Lantanida", 9, 6, "Penghasil warna merah dan biru pada layar fosfor."),
            PeriodicElementEntity(64, "Gd", "Gadolinium", "Gadolinium", "157.3", "Lantanida", 10, 6, "Digunakan sebagai zat kontras MRI."),
            PeriodicElementEntity(65, "Tb", "Terbium", "Terbium", "158.9", "Lantanida", 11, 6, "Menghasilkan pendaran hijau pada lampu hemat energi."),
            PeriodicElementEntity(66, "Dy", "Disprosium", "Dysprosium", "162.5", "Lantanida", 12, 6, "Meningkatkan daya tahan magnet motor kendaraan listrik."),
            PeriodicElementEntity(67, "Ho", "Holmium", "Holmium", "164.9", "Lantanida", 13, 6, "Memiliki momen magnetik tertinggi di antara unsur alami."),
            PeriodicElementEntity(68, "Er", "Erbium", "Erbium", "167.3", "Lantanida", 14, 6, "Penguat sinyal pada kabel serat optik internet."),
            PeriodicElementEntity(69, "Tm", "Tulium", "Thulium", "168.9", "Lantanida", 15, 6, "Sumber sinar-X portabel dan laser medis."),
            PeriodicElementEntity(70, "Yb", "Iterbium", "Ytterbium", "173.1", "Lantanida", 16, 6, "Dipakai dalam jam atom optik berpresisi sangat tinggi."),
            PeriodicElementEntity(71, "Lu", "Lutesium", "Lutetium", "175.0", "Lantanida", 17, 6, "Lantanida terpadat dan terkeras."),
            PeriodicElementEntity(72, "Hf", "Hafnium", "Hafnium", "178.5", "Logam Transisi", 4, 6, "Penyerap neutron pada batang kendali reaktor."),
            PeriodicElementEntity(73, "Ta", "Tantalum", "Tantalum", "180.9", "Logam Transisi", 5, 6, "Kapasitor berukuran mikro pada ponsel pintar."),
            PeriodicElementEntity(74, "W", "Wolfram", "Tungsten", "183.8", "Logam Transisi", 6, 6, "Memiliki titik leleh tertinggi di antara semua logam (3422°C)."),
            PeriodicElementEntity(75, "Re", "Renium", "Rhenium", "186.2", "Logam Transisi", 7, 6, "Paduan bilah turbin mesin jet bersuhu tinggi."),
            PeriodicElementEntity(76, "Os", "Osmium", "Osmium", "190.2", "Logam Transisi", 8, 6, "Unsur alami paling padat di bumi."),
            PeriodicElementEntity(77, "Ir", "Iridium", "Iridium", "192.2", "Logam Transisi", 9, 6, "Logam paling tahan korosi dan melimpah di meteorit."),
            PeriodicElementEntity(78, "Pt", "Platina", "Platinum", "195.1", "Logam Transisi", 10, 6, "Katalis unggulan dan logam mulia berharga."),
            PeriodicElementEntity(79, "Au", "Emas", "Gold", "197.0", "Logam Transisi", 11, 6, "Logam mulia sangat tahan korosi dan konduktor andal."),
            PeriodicElementEntity(80, "Hg", "Raksa", "Mercury", "200.6", "Logam Transisi", 12, 6, "Satu-satunya logam cair pada suhu kamar."),
            PeriodicElementEntity(81, "Tl", "Talium", "Thallium", "204.4", "Logam", 13, 6, "Logam lunak yang dipakai pada detektor inframerah."),
            PeriodicElementEntity(82, "Pb", "Timbal", "Lead", "207.2", "Logam", 14, 6, "Pelindung radiasi sinar-X dan aki timbal-asam."),
            PeriodicElementEntity(83, "Bi", "Bismut", "Bismuth", "209.0", "Logam", 15, 6, "Membentuk kristal pelangi dan aman sebagai pengganti timbal."),
            PeriodicElementEntity(84, "Po", "Polonium", "Polonium", "(209)", "Logam", 16, 6, "Unsur radioaktif yang ditemukan oleh Marie & Pierre Curie."),
            PeriodicElementEntity(85, "At", "Astatin", "Astatine", "(210)", "Halogen", 17, 6, "Unsur alami paling langka di kerak bumi."),
            PeriodicElementEntity(86, "Rn", "Radon", "Radon", "(222)", "Gas Mulia", 18, 6, "Gas mulia radioaktif hasil peluruhan radium."),
            PeriodicElementEntity(87, "Fr", "Fransium", "Francium", "(223)", "Logam Alkali", 1, 7, "Logam alkali sangat tidak stabil dan langka."),
            PeriodicElementEntity(88, "Ra", "Radium", "Radium", "(226)", "Alkali Tanah", 2, 7, "Alkali tanah radioaktif yang berpendar biru lemah."),
            PeriodicElementEntity(89, "Ac", "Aktinium", "Actinium", "(227)", "Aktinida", 3, 7, "Unsur awal deret Aktinida."),
            PeriodicElementEntity(90, "Th", "Torium", "Thorium", "232.0", "Aktinida", 4, 7, "Bahan bakar nuklir alternatif yang melimpah."),
            PeriodicElementEntity(91, "Pa", "Protaktinium", "Protactinium", "231.0", "Aktinida", 5, 7, "Aktinida langka dan beracun secara radiologis."),
            PeriodicElementEntity(92, "U", "Uranium", "Uranium", "238.0", "Aktinida", 6, 7, "Bahan bakar utama pembangkit listrik tenaga nuklir."),
            PeriodicElementEntity(93, "Np", "Neptunium", "Neptunium", "(237)", "Aktinida", 7, 7, "Unsur transuranium sintetis pertama."),
            PeriodicElementEntity(94, "Pu", "Plutonium", "Plutonium", "(244)", "Aktinida", 8, 7, "Sumber energi baterai radioisotop wahana antariksa."),
            PeriodicElementEntity(95, "Am", "Amerisium", "Americium", "(243)", "Aktinida", 9, 7, "Digunakan pada detektor asap rumah tangga."),
            PeriodicElementEntity(96, "Cm", "Kurium", "Curium", "(247)", "Aktinida", 10, 7, "Dipakai pada spektrometer sinar-X penjelajah Mars."),
            PeriodicElementEntity(97, "Bk", "Berkelium", "Berkelium", "(247)", "Aktinida", 11, 7, "Ditemukan di Berkeley untuk sintesis unsur lebih berat."),
            PeriodicElementEntity(98, "Cf", "Kalifornium", "Californium", "(251)", "Aktinida", 12, 7, "Pemancar neutron kuat untuk pemindaian mineral."),
            PeriodicElementEntity(99, "Es", "Einsteinium", "Einsteinium", "(252)", "Aktinida", 13, 7, "Dinamai untuk menghormati Albert Einstein."),
            PeriodicElementEntity(100, "Fm", "Fermium", "Fermium", "(257)", "Aktinida", 14, 7, "Dinamai dari fisikawan nuklir Enrico Fermi."),
            PeriodicElementEntity(101, "Md", "Mendelevium", "Mendelevium", "(258)", "Aktinida", 15, 7, "Dinamai dari pencipta tabel periodik Dmitri Mendeleev."),
            PeriodicElementEntity(102, "No", "Nobelium", "Nobelium", "(259)", "Aktinida", 16, 7, "Dinamai untuk menghormati Alfred Nobel."),
            PeriodicElementEntity(103, "Lr", "Lawrensium", "Lawrencium", "(266)", "Aktinida", 17, 7, "Unsur terakhir dalam deret Aktinida."),
            PeriodicElementEntity(104, "Rf", "Ruterfordium", "Rutherfordium", "(267)", "Logam Transisi", 4, 7, "Unsur transaktinida pertama, dinamai dari Ernest Rutherford."),
            PeriodicElementEntity(105, "Db", "Dubnium", "Dubnium", "(268)", "Logam Transisi", 5, 7, "Unsur superberat golongan 5."),
            PeriodicElementEntity(106, "Sg", "Seaborgium", "Seaborgium", "(269)", "Logam Transisi", 6, 7, "Dinamai dari kimiawan Glenn T. Seaborg."),
            PeriodicElementEntity(107, "Bh", "Bohrium", "Bohrium", "(270)", "Logam Transisi", 7, 7, "Dinamai dari fisikawan kuantum Niels Bohr."),
            PeriodicElementEntity(108, "Hs", "Hasium", "Hassium", "(277)", "Logam Transisi", 8, 7, "Unsur sintetis superberat golongan 8."),
            PeriodicElementEntity(109, "Mt", "Meitnerium", "Meitnerium", "(278)", "Unsur Superberat", 9, 7, "Dinamai dari fisikawan nuklir Lise Meitner."),
            PeriodicElementEntity(110, "Ds", "Darmstadtium", "Darmstadtium", "(281)", "Unsur Superberat", 10, 7, "Disintesis di GSI Darmstadt, Jerman."),
            PeriodicElementEntity(111, "Rg", "Roentgenium", "Roentgenium", "(282)", "Unsur Superberat", 11, 7, "Dinamai dari penemu sinar-X Wilhelm Röntgen."),
            PeriodicElementEntity(112, "Cn", "Kopernisium", "Copernicium", "(285)", "Unsur Superberat", 12, 7, "Dinamai dari astronom Nicolaus Copernicus."),
            PeriodicElementEntity(113, "Nh", "Nihonium", "Nihonium", "(286)", "Unsur Superberat", 13, 7, "Unsur pertama yang ditemukan di Asia (Jepang)."),
            PeriodicElementEntity(114, "Fl", "Flerovium", "Flerovium", "(289)", "Unsur Superberat", 14, 7, "Unsur superberat golongan 14."),
            PeriodicElementEntity(115, "Mc", "Moskovium", "Moscovium", "(290)", "Unsur Superberat", 15, 7, "Unsur superberat golongan 15."),
            PeriodicElementEntity(116, "Lv", "Livermorium", "Livermorium", "(293)", "Unsur Superberat", 16, 7, "Unsur superberat golongan 16."),
            PeriodicElementEntity(117, "Ts", "Tenesin", "Tennessine", "(294)", "Unsur Superberat", 17, 7, "Unsur superberat kedua terakhir pada periode 7."),
            PeriodicElementEntity(118, "Og", "Oganeson", "Oganesson", "(294)", "Unsur Superberat", 18, 7, "Unsur terberat di tabel periodik IUPAC (nomor atom 118)."),
        )

        fun defaultDayPreps(): List<DayPrepEntity> = listOf(
            DayPrepEntity(1, "Putih Abu-Abu & Topi Upacara", "Kelompok A • Menyapu & Rapikan Meja", "07:00", "09:30 & 12:00", "Buku Matematika\nBuku B. Indonesia\nTopi & Dasi"),
            DayPrepEntity(2, "Putih Abu-Abu", "Kelompok B • Bersihkan Papan Tulis", "07:00", "09:30 & 12:00", "Buku Fisika\nKalkulator Ilmiah\nBuku Sejarah"),
            DayPrepEntity(3, "Batik Sekolah", "Kelompok C • Siram Tanaman & Sampah", "07:00", "09:30 & 12:00", "Buku Kimia\nTabel Periodik\nJas Lab"),
            DayPrepEntity(4, "Seragam Olahraga + Putih", "Kelompok D • Sapu Lorong Kelas", "07:00", "09:30 & 12:00", "Baju Olahraga\nBuku Biologi\nBotol Minum"),
            DayPrepEntity(5, "Pramuka Lengkap", "Kelompok E • Cek Kebersihan Laci", "07:00", "09:15 & 11:30", "Buku B. Inggris\nKamus / E-Book\nHasduk Pramuka"),
            DayPrepEntity(6, "Kaos Ekskul / Bebas Rapi", "Piket Bersama", "07:30", "09:30", "Perlengkapan Ekskul\nCatatan Ringkas"),
        )

        fun defaultGroupSubmissions(): List<GroupSubmissionEntity> {
            val today = DateUtils.todayKey()
            return listOf(
                GroupSubmissionEntity(
                    subject = "Fisika",
                    taskTitle = "Laporan Praktikum Hukum Newton",
                    description = "Unggah slide presentasi dan tabel hasil percobaan gaya gesek.",
                    groupName = "Kelompok 2 - Gaya",
                    members = "Raka, Sinta, Dika",
                    dueDateKey = DateUtils.offsetDaysKey(today, 3),
                    status = SubmissionStatus.PROSES.name,
                    submissionNote = "",
                    updatedAtKey = today,
                ),
                GroupSubmissionEntity(
                    subject = "Kimia",
                    taskTitle = "Poster Ikatan Kimia",
                    description = "Buat infografis perbedaan ikatan ion dan kovalen per kelompok.",
                    groupName = "Kelompok 4 - Kovalen",
                    members = "Nadia, Fajar, Bagas",
                    dueDateKey = DateUtils.offsetDaysKey(today, 6),
                    status = SubmissionStatus.BELUM.name,
                    submissionNote = "",
                    updatedAtKey = today,
                ),
            )
        }

        private class SeedCallback : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    INSTANCE?.let { database ->
                        val dao = database.studentDao()
                        if (dao.getDayPrepCount() == 0) {
                            seedStudentData(dao)
                        }
                        if (dao.getPeriodicElementCount() == 0) {
                            dao.insertPeriodicElements(defaultPeriodicElements())
                        }
                    }
                }
            }

            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    INSTANCE?.let { database ->
                        val dao = database.studentDao()
                        if (dao.getPeriodicElementCount() < 118) {
                            dao.insertPeriodicElementsIgnore(defaultPeriodicElements())
                        }
                        if (dao.getGroupSubmissionCount() == 0) {
                            seedGroupSubmissions(dao)
                        }
                        if (dao.getStickyNoteCount() == 0) {
                            seedStickyNotes(dao)
                        }
                    }
                }
            }
        }

        private suspend fun seedGroupSubmissions(dao: StudentDao) {
            dao.insertGroupSubmissions(defaultGroupSubmissions())
        }

        private suspend fun seedStickyNotes(dao: StudentDao) {
            val today = DateUtils.todayKey()
            dao.insertStickyNotes(
                listOf(
                    StickyNoteEntity(
                        title = "Rumus Invers 2x2",
                        content = "det(A) = ad - bc. Tukar posisi a & d, ubah tanda b & c.",
                        colorTone = StickyNoteTone.LAVENDER.name,
                        sortOrder = 0,
                        updatedAtKey = today,
                    ),
                    StickyNoteEntity(
                        title = "Bawa Jas Lab Besok",
                        content = "Praktikum Kimia jam ke-1 di Lab Kimia. Jangan lupa kacamata pelindung!",
                        colorTone = StickyNoteTone.MINT.name,
                        sortOrder = 1,
                        updatedAtKey = today,
                    ),
                )
            )
        }

        private suspend fun seedStudentData(dao: StudentDao) {
            val today = DateUtils.todayKey()
            val tomorrow = DateUtils.tomorrowKey()
            val plus2 = DateUtils.offsetDaysKey(today, 2)
            val plus3 = DateUtils.offsetDaysKey(today, 3)
            val plus5 = DateUtils.offsetDaysKey(today, 5)
            val plus9 = DateUtils.offsetDaysKey(today, 9)

            dao.insertDayPreps(defaultDayPreps())

            dao.insertScheduleItems(
                listOf(
                    ScheduleItemEntity(dayOfWeek = 1, weekType = WeekType.ALL.name, subject = "Upacara Bendera", teacher = "Pembina", room = "Lapangan", startTime = "07:00", endTime = "07:45"),
                    ScheduleItemEntity(dayOfWeek = 1, weekType = WeekType.ALL.name, subject = "Matematika Wajib", teacher = "Pak Hendra", room = "R. XI-A", startTime = "07:45", endTime = "09:30"),
                    ScheduleItemEntity(dayOfWeek = 1, weekType = WeekType.GANJIL.name, subject = "Informatika (Ganjil)", teacher = "Bu Rina", room = "Lab Komp", startTime = "09:45", endTime = "11:15"),
                    ScheduleItemEntity(dayOfWeek = 1, weekType = WeekType.GENAP.name, subject = "Seni Budaya (Genap)", teacher = "Pak Dedi", room = "Studio Seni", startTime = "09:45", endTime = "11:15"),
                    ScheduleItemEntity(dayOfWeek = 2, weekType = WeekType.ALL.name, subject = "Fisika", teacher = "Bu Sari", room = "Lab Fisika", startTime = "07:00", endTime = "08:30"),
                    ScheduleItemEntity(dayOfWeek = 2, weekType = WeekType.ALL.name, subject = "Bahasa Indonesia", teacher = "Pak Andi", room = "R. XI-A", startTime = "08:30", endTime = "10:00"),
                    ScheduleItemEntity(dayOfWeek = 2, weekType = WeekType.ALL.name, subject = "Sejarah Indonesia", teacher = "Bu Ratna", room = "R. XI-A", startTime = "10:15", endTime = "11:45"),
                    ScheduleItemEntity(dayOfWeek = 3, weekType = WeekType.ALL.name, subject = "Kimia", teacher = "Pak Yoga", room = "Lab Kimia", startTime = "07:00", endTime = "08:30"),
                    ScheduleItemEntity(dayOfWeek = 3, weekType = WeekType.GANJIL.name, subject = "Bahasa Inggris (Ganjil)", teacher = "Miss Clara", room = "R. Bahasa", startTime = "08:30", endTime = "10:00"),
                    ScheduleItemEntity(dayOfWeek = 3, weekType = WeekType.GENAP.name, subject = "PKWU (Genap)", teacher = "Bu Dewi", room = "R. XI-A", startTime = "08:30", endTime = "10:00"),
                    ScheduleItemEntity(dayOfWeek = 4, weekType = WeekType.ALL.name, subject = "PJOK", teacher = "Pak Teguh", room = "GOR", startTime = "07:00", endTime = "08:30"),
                    ScheduleItemEntity(dayOfWeek = 4, weekType = WeekType.ALL.name, subject = "Biologi", teacher = "Bu Lestari", room = "Lab Bio", startTime = "08:45", endTime = "10:15"),
                    ScheduleItemEntity(dayOfWeek = 5, weekType = WeekType.ALL.name, subject = "Bahasa Inggris", teacher = "Miss Clara", room = "R. XI-A", startTime = "07:00", endTime = "08:30"),
                    ScheduleItemEntity(dayOfWeek = 5, weekType = WeekType.ALL.name, subject = "Pendidikan Agama", teacher = "Pak Malik", room = "R. XI-A", startTime = "08:30", endTime = "10:00"),
                    ScheduleItemEntity(dayOfWeek = 6, weekType = WeekType.ALL.name, subject = "Pembinaan Olimpiade", teacher = "Tim Guru", room = "Aula", startTime = "08:00", endTime = "10:00"),
                )
            )

            dao.insertGrades(
                listOf(
                    GradeEntity(subject = "Matematika Wajib", uhScore = 90.0, utsScore = 88.0, uasScore = 92.0),
                    GradeEntity(subject = "Fisika", uhScore = 86.0, utsScore = 84.0, uasScore = 89.0),
                    GradeEntity(subject = "Kimia", uhScore = 88.0, utsScore = 87.0, uasScore = 90.0),
                    GradeEntity(subject = "Bahasa Inggris", uhScore = 92.0, utsScore = 90.0, uasScore = 94.0),
                    GradeEntity(subject = "Biologi", uhScore = 85.0, utsScore = 86.0, uasScore = 88.0),
                )
            )

            dao.insertExams(
                listOf(
                    ExamEntity(title = "UH Matriks & Transformasi", subject = "Matematika Wajib", examType = "UH", dateKey = plus2, startTime = "07:45", topicsRaw = "1|Operasi Matriks 2x2 & 3x3\n0|Determinan & Invers\n0|Latihan Soal Transformasi"),
                    ExamEntity(title = "UTS Bahasa Inggris", subject = "Bahasa Inggris", examType = "UTS", dateKey = plus5, startTime = "08:00", topicsRaw = "1|Analytical Exposition Text\n0|Passive Voice\n0|Listening Practice"),
                    ExamEntity(title = "Praktikum & Ujian Kimia", subject = "Kimia", examType = "UAS", dateKey = plus9, startTime = "09:00", topicsRaw = "0|Struktur Atom & Tabel Periodik\n0|Ikatan Kimia\n0|Stoikiometri Larutan"),
                )
            )

            dao.insertAcademicEvents(
                listOf(
                    AcademicEventEntity(title = "Pekan UTS Semester Ganjil", dateKey = plus5, eventType = AcademicEventType.UJIAN.name, notes = "Seragam putih abu-abu rapi & kartu ujian"),
                    AcademicEventEntity(title = "Hari Libur Nasional Natal", dateKey = DateUtils.offsetDaysKey(today, 19), eventType = AcademicEventType.LIBUR.name, notes = "Sekolah libur nasional"),
                    AcademicEventEntity(title = "Pembagian Rapor Semester", dateKey = DateUtils.offsetDaysKey(today, 14), eventType = AcademicEventType.KEGIATAN.name, notes = "Kehadiran orang tua pukul 08:00"),
                )
            )

            dao.insertAttendanceList(
                listOf(
                    AttendanceEntity(dateKey = DateUtils.offsetDaysKey(today, -4), status = AttendanceStatus.HADIR.name, notes = "Masuk tepat waktu"),
                    AttendanceEntity(dateKey = DateUtils.offsetDaysKey(today, -3), status = AttendanceStatus.HADIR.name, notes = "Hadir penuh"),
                    AttendanceEntity(dateKey = DateUtils.offsetDaysKey(today, -2), status = AttendanceStatus.IZIN.name, notes = "Lomba karya ilmiah"),
                    AttendanceEntity(dateKey = DateUtils.offsetDaysKey(today, -1), status = AttendanceStatus.HADIR.name, notes = "Hadir penuh"),
                    AttendanceEntity(dateKey = today, status = AttendanceStatus.HADIR.name, notes = "Hari ini hadir"),
                )
            )

            val t1 = dao.insertTask(
                TaskEntity(
                    title = "Latihan Soal Matriks Hal. 42",
                    subject = "Matematika Wajib",
                    notes = "Kerjakan nomor 1-10 lengkap dengan cara di buku tulis.",
                    taskType = TaskType.INDIVIDU.name,
                    submissionStatus = SubmissionStatus.PROSES.name,
                    priority = TaskPriority.HIGH.name,
                    dueDateKey = tomorrow,
                    dueTime = "07:30",
                    isCompleted = false,
                )
            )
            dao.insertSubtasks(
                listOf(
                    SubtaskEntity(taskId = t1, title = "Nomor 1-5 Operasi Matriks", isDone = true),
                    SubtaskEntity(taskId = t1, title = "Nomor 6-10 Invers Matriks", isDone = false),
                    SubtaskEntity(taskId = t1, title = "Foto & unggah ke portal kelas", isDone = false),
                )
            )

            val t2 = dao.insertTask(
                TaskEntity(
                    title = "Laporan Praktikum Hukum Newton",
                    subject = "Fisika",
                    notes = "Buat slide presentasi dan tabel hasil percobaan.",
                    taskType = TaskType.KELOMPOK.name,
                    groupMembers = "Raka, Sinta, Dika",
                    submissionStatus = SubmissionStatus.BELUM.name,
                    priority = TaskPriority.HIGH.name,
                    dueDateKey = plus3,
                    dueTime = "15:00",
                    isCompleted = false,
                )
            )
            dao.insertSubtasks(
                listOf(
                    SubtaskEntity(taskId = t2, title = "Hitung rata-rata waktu percobaan", isDone = true),
                    SubtaskEntity(taskId = t2, title = "Susun kesimpulan & grafik", isDone = false),
                )
            )

            dao.insertTask(
                TaskEntity(
                    title = "Resensi Novel Laskar Pelangi",
                    subject = "Bahasa Indonesia",
                    notes = "Minimal 2 halaman A4.",
                    taskType = TaskType.INDIVIDU.name,
                    submissionStatus = SubmissionStatus.DIKUMPULKAN.name,
                    priority = TaskPriority.MEDIUM.name,
                    dueDateKey = today,
                    dueTime = "10:00",
                    isCompleted = true,
                )
            )

            dao.insertExtracurriculars(
                listOf(
                    ExtracurricularEntity(name = "Karya Ilmiah Remaja (KIR)", dayOfWeek = 3, timeRange = "15:00 - 16:30", location = "Lab Sains", coach = "Bu Lestari"),
                    ExtracurricularEntity(name = "Pramuka Wajib", dayOfWeek = 5, timeRange = "14:00 - 16:00", location = "Lapangan Utama", coach = "Kak Bagas"),
                    ExtracurricularEntity(name = "Basket Sekolah", dayOfWeek = 6, timeRange = "08:30 - 10:30", location = "Lapangan Basket", coach = "Coach Kevin"),
                )
            )

            dao.insertFinanceTxList(
                listOf(
                    FinanceTxEntity(title = "Uang Saku Mingguan", amount = 150000L, isIncome = true, category = "Uang Jajan", dateKey = DateUtils.offsetDaysKey(today, -2)),
                    FinanceTxEntity(title = "Makan Siang Kantin", amount = 18000L, isIncome = false, category = "Kantin", dateKey = DateUtils.offsetDaysKey(today, -1)),
                    FinanceTxEntity(title = "Beli Buku Tulis & Pulpen", amount = 22000L, isIncome = false, category = "Alat Tulis", dateKey = today),
                )
            )

            dao.insertCashDues(
                listOf(
                    CashDueEntity(label = "Kas Minggu 1", amount = 10000L, isPaid = true, paidDateKey = DateUtils.offsetDaysKey(today, -7)),
                    CashDueEntity(label = "Kas Minggu 2", amount = 10000L, isPaid = false, paidDateKey = null),
                    CashDueEntity(label = "Kas Minggu 3", amount = 10000L, isPaid = false, paidDateKey = null),
                )
            )

            dao.insertSavingsGoals(
                listOf(
                    SavingsGoalEntity(title = "Sepatu Olahraga Baru", targetAmount = 350000L, savedAmount = 210000L),
                    SavingsGoalEntity(title = "Buku Persiapan UTBK", targetAmount = 150000L, savedAmount = 95000L),
                )
            )

            dao.insertEBooks(
                listOf(
                    EBookEntity(title = "Matematika SMA Kelas XI", subject = "Matematika Wajib", author = "Kemendikbud", totalPages = 240, currentPage = 68, summary = "Bab 1: Induksi Matematika\nBab 2: Program Linear\nBab 3: Matriks & Determinan\nBab 4: Transformasi Geometri"),
                    EBookEntity(title = "Fisika Dasar & Mekanika", subject = "Fisika", author = "Tim Sains Nusantara", totalPages = 196, currentPage = 42, summary = "Bab 1: Kinematika Gerak\nBab 2: Hukum Newton\nBab 3: Usaha & Energi\nBab 4: Momentum & Impuls"),
                    EBookEntity(title = "English Grammar Essentials", subject = "Bahasa Inggris", author = "Clara Wijaya", totalPages = 148, currentPage = 90, summary = "Unit 1: Tenses Mastery\nUnit 2: Passive Voice\nUnit 3: Conditional Sentences\nUnit 4: Exposition Texts"),
                )
            )

            dao.insertStudyNotes(
                listOf(
                    StudyNoteEntity(title = "Rumus Cepat Invers Matriks 2x2", subject = "Matematika Wajib", content = "Untuk A = [[a, b], [c, d]], det(A) = ad - bc. A^-1 = (1/det(A)) * [[d, -b], [-c, a]].", createdDateKey = today),
                    StudyNoteEntity(title = "Ringkasan Ikatan Ion vs Kovalen", subject = "Kimia", content = "Ikatan ion: serah terima elektron (logam + nonlogam). Ikatan kovalen: pemakaian bersama pasangan elektron (nonlogam + nonlogam).", createdDateKey = DateUtils.offsetDaysKey(today, -1)),
                )
            )

            dao.insertFlashcards(
                listOf(
                    FlashcardEntity(subject = "Fisika", question = "Apa bunyi Hukum II Newton?", answer = "Percepatan benda berbanding lurus dengan gaya total dan berbanding terbalik dengan massanya (F = m × a).", mastered = false),
                    FlashcardEntity(subject = "Kimia", question = "Apa simbol kimia untuk Emas dan Natrium?", answer = "Emas = Au (Aurum), Natrium = Na (Natrium).", mastered = true),
                    FlashcardEntity(subject = "Bahasa Inggris", question = "Kapan kita menggunakan Passive Voice?", answer = "Ketika fokus kalimat ada pada objek/penerima aksi, bukan pelakunya (be + V3).", mastered = false),
                )
            )

            seedGroupSubmissions(dao)
            seedStickyNotes(dao)
            dao.insertPeriodicElements(defaultPeriodicElements())
        }
    }
}
