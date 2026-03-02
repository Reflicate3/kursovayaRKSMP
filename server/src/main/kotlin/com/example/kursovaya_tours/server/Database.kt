package com.example.kursovaya_tours.server

import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import java.io.File

object UsersTable : Table("users") {
    val id = integer("id").autoIncrement()
    val name = varchar("name", 120)
    val email = varchar("email", 120).uniqueIndex()
    val passwordHash = varchar("password_hash", 128)
    val phone = varchar("phone", 32).nullable()
    val createdAt = varchar("created_at", 32)

    override val primaryKey = PrimaryKey(id)
}

object ToursTable : Table("tours") {
    val id = varchar("id", 64)
    val title = varchar("title", 150)
    val country = varchar("country", 80)
    val city = varchar("city", 80)
    val startDate = varchar("start_date", 32)
    val endDate = varchar("end_date", 32)
    val price = integer("price")
    val description = varchar("description", 500)
    val hotel = varchar("hotel", 120).nullable()
    val imageUrl = varchar("image_url", 255).nullable()

    override val primaryKey = PrimaryKey(id)
}

object BookingsTable : Table("bookings") {
    val id = varchar("id", 64)
    val userId = integer("user_id").references(UsersTable.id)
    val tourId = varchar("tour_id", 64).references(ToursTable.id)
    val tourTitle = varchar("tour_title", 150)
    val dates = varchar("dates", 64)
    val personsCount = integer("persons_count")
    val totalPrice = integer("total_price")
    val status = varchar("status", 24)
    val phone = varchar("phone", 32)
    val createdAt = varchar("created_at", 32)

    override val primaryKey = PrimaryKey(id)
}

object DatabaseFactory {
    fun init() {
        val dbPath = System.getenv("TOURS_DB_PATH") ?: "server-data/tours.db"
        File(dbPath).parentFile?.mkdirs()
        Database.connect("jdbc:sqlite:$dbPath", driver = "org.sqlite.JDBC")

        transaction {
            SchemaUtils.create(UsersTable, ToursTable, BookingsTable)
            seedToursIfNeeded()
            seedDefaultUserIfNeeded()
        }
    }

    private fun seedDefaultUserIfNeeded() {
        if (UsersTable.selectAll().empty()) {
            UsersTable.insert {
                it[name] = "Иван"
                it[email] = "ivan@example.com"
                it[passwordHash] = PasswordHasher.hash("123456")
                it[phone] = "+79001234567"
                it[createdAt] = DateFormats.nowDateTime()
            }
        }
    }

    private fun seedToursIfNeeded() {
        if (!ToursTable.selectAll().empty()) return

        TourSeedData.allTours.forEach { tour ->
            ToursTable.insert {
                it[id] = tour.id
                it[title] = tour.title
                it[country] = tour.country
                it[city] = tour.city
                it[startDate] = tour.startDate
                it[endDate] = tour.endDate
                it[price] = tour.price
                it[description] = tour.description
                it[hotel] = tour.hotel
                it[imageUrl] = null
            }
        }
    }
}

data class SeedTour(
    val id: String,
    val title: String,
    val country: String,
    val city: String,
    val startDate: String,
    val endDate: String,
    val price: Int,
    val description: String,
    val hotel: String
)

object TourSeedData {
    val allTours = listOf(
        SeedTour("1", "Пляжный релакс", "Турция", "Анталья", "12.06.2026", "21.06.2026", 86000, "Комфортный отдых у моря по системе all inclusive.", "Sea Breeze Resort 5*"),
        SeedTour("2", "Семейные каникулы", "Турция", "Кемер", "18.06.2026", "27.06.2026", 92000, "Зелёные бухты, детская анимация и удобный трансфер.", "Kemer Family Club 4*"),
        SeedTour("3", "Премиум у побережья", "Турция", "Белек", "02.07.2026", "10.07.2026", 138000, "Отель с гольф-полями и собственным пляжем.", "Belek Royal 5*"),
        SeedTour("4", "Морской бриз", "Турция", "Мармарис", "15.07.2026", "23.07.2026", 97000, "Яхтенные прогулки и живописная набережная.", "Marina Bay Hotel 4*"),
        SeedTour("5", "Красное море", "Египет", "Хургада", "08.08.2026", "16.08.2026", 88000, "Коралловые рифы и насыщенная экскурсионная программа.", "Sunny Reef Resort 4*"),
        SeedTour("6", "Дайвинг и солнце", "Египет", "Шарм-эль-Шейх", "20.09.2026", "29.09.2026", 94000, "Лучшие споты для дайвинга и тёплое море.", "Sharm Pearl 5*"),
        SeedTour("7", "Город будущего", "ОАЭ", "Дубай", "04.07.2026", "10.07.2026", 112000, "Современная архитектура, шопинг и пляжный отдых.", "Marina Grand Hotel 4*"),
        SeedTour("8", "Восточная классика", "ОАЭ", "Абу-Даби", "12.10.2026", "18.10.2026", 118000, "Культурные достопримечательности и комфортные пляжи.", "Corniche Palace 5*"),
        SeedTour("9", "Тихий отдых у залива", "ОАЭ", "Рас-эль-Хайма", "25.10.2026", "02.11.2026", 109000, "Неспешный отдых и панорамные виды на горы.", "Ras Bay Resort 5*"),
        SeedTour("10", "Тропический отпуск", "Таиланд", "Пхукет", "02.11.2026", "12.11.2026", 132000, "Песчаные пляжи, яркая ночная жизнь и острова.", "Palm Bay Hotel 4*"),
        SeedTour("11", "Азия без спешки", "Таиланд", "Самуи", "15.11.2026", "25.11.2026", 125000, "Спокойные пляжи и атмосфера тропического острова.", "Samui Tropic 4*"),
        SeedTour("12", "Энергия курорта", "Таиланд", "Паттайя", "22.11.2026", "30.11.2026", 101000, "Развлечения, экскурсии и удобная городская инфраструктура.", "Pattaya Center 4*"),
        SeedTour("13", "Природа и лагуны", "Таиланд", "Краби", "05.12.2026", "14.12.2026", 128000, "Изумрудные воды, скалы и морские экскурсии.", "Krabi Horizon 4*"),
        SeedTour("14", "Вкус Грузии", "Грузия", "Тбилиси", "14.05.2026", "19.05.2026", 53000, "Гастротур и прогулки по старому городу.", "Tbilisi Inn 3*"),
        SeedTour("15", "Морское побережье Кавказа", "Грузия", "Батуми", "03.07.2026", "10.07.2026", 61000, "Пляжи, набережная и мягкий климат.", "Batumi Coast 4*"),
        SeedTour("16", "Белые ночи", "Россия", "Санкт-Петербург", "10.06.2026", "15.06.2026", 48000, "Экскурсии по дворцам, каналам и музеям.", "Невский Арт 3*"),
        SeedTour("17", "Солнечный Сочи", "Россия", "Сочи", "20.06.2026", "29.06.2026", 69000, "Море, горы и курортные парки.", "Южный Бриз 4*"),
        SeedTour("18", "Зимняя Арктика", "Россия", "Мурманск", "14.12.2026", "18.12.2026", 54000, "Охота за северным сиянием и арктическая кухня.", "Полярная Звезда 3*"),
        SeedTour("19", "Горнолыжный сезон", "Россия", "Красная Поляна", "08.01.2027", "15.01.2027", 76000, "Катание на трассах и уютные шале.", "Snow Peak 4*"),
        SeedTour("20", "Балтийский уикенд", "Россия", "Калининград", "06.08.2026", "11.08.2026", 47000, "Европейская архитектура и морской воздух.", "Amber House 3*"),
        SeedTour("21", "Каникулы в Казани", "Россия", "Казань", "17.09.2026", "22.09.2026", 45000, "История, гастрономия и современный центр.", "Кремль Плаза 4*"),
        SeedTour("22", "Лед Байкала", "Россия", "Иркутск", "03.02.2027", "09.02.2027", 82000, "Зимние маршруты по Байкалу и этноэкскурсии.", "Байкал Вид 4*"),
        SeedTour("23", "Алтайские просторы", "Россия", "Горно-Алтайск", "21.07.2026", "28.07.2026", 74000, "Горы, озёра и треккинг с гидом.", "Алтай Парк 3*"),
        SeedTour("24", "Карельские озёра", "Россия", "Петрозаводск", "11.08.2026", "16.08.2026", 52000, "Эко-маршруты и отдых на природе.", "Север Лодж 3*"),
        SeedTour("25", "Римские каникулы", "Италия", "Рим", "18.05.2026", "25.05.2026", 98000, "Исторический центр и музеи мирового уровня.", "Roma Centro 4*"),
        SeedTour("26", "Венецианская романтика", "Италия", "Венеция", "09.06.2026", "15.06.2026", 116000, "Каналы, дворцы и атмосферные прогулки.", "Laguna Palace 4*"),
        SeedTour("27", "Средиземноморская классика", "Испания", "Барселона", "24.06.2026", "01.07.2026", 122000, "Архитектура Гауди, пляжи и тапас.", "Barcelona Port 4*"),
        SeedTour("28", "Островной отдых", "Греция", "Ираклион", "13.07.2026", "22.07.2026", 119000, "Пляжи Крита и древние археологические памятники.", "Crete Sun 4*"),
        SeedTour("29", "Экзотика Вьетнама", "Вьетнам", "Нячанг", "05.10.2026", "14.10.2026", 107000, "Тропическое море и активные экскурсии.", "Nha Trang Bay 4*"),
        SeedTour("30", "Панорамы Азии", "Вьетнам", "Дананг", "16.10.2026", "24.10.2026", 113000, "Современный курорт и природные достопримечательности.", "Danang Beach Hotel 4*"),
        SeedTour("31", "Город контрастов", "Азербайджан", "Баку", "07.09.2026", "12.09.2026", 58000, "Старый город, море и национальная кухня.", "Caspian View 4*"),
        SeedTour("32", "Гостеприимный Ереван", "Армения", "Ереван", "23.09.2026", "28.09.2026", 56000, "Гастрономические маршруты и культурные туры.", "Ararat Plaza 4*"),
        SeedTour("33", "Океан и джунгли", "Шри-Ланка", "Коломбо", "04.12.2026", "13.12.2026", 134000, "Пляжный отдых, чайные плантации и сафари.", "Colombo Coast 5*"),
        SeedTour("34", "Пустыня и небоскрёбы", "ОАЭ", "Дубай", "09.11.2026", "15.11.2026", 121000, "Сафари по пустыне и вечерние круизы.", "Downtown Sky 5*"),
        SeedTour("35", "Тёплая зима у моря", "Египет", "Хургада", "08.01.2027", "16.01.2027", 91000, "Солнечный отдых в зимний сезон.", "Coral Sands 4*")
    )
}
