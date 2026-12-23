package com.schoolos.app

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {
    private val bg = Color.rgb(15, 17, 29)
    private val panel = Color.rgb(27, 30, 48)
    private val accent = Color.rgb(155, 110, 255)
    private val fg = Color.rgb(245, 244, 255)
    private val muted = Color.rgb(165, 166, 190)
    private lateinit var body: LinearLayout
    private var current = "День"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showApp()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun showApp() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }
        val header = TextView(this).apply {
            text = "SchoolOS"
            textSize = 25f
            setTextColor(fg)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(20), dp(22), dp(20), dp(5))
        }
        val subtitle = TextView(this).apply {
            text = "Твой школьный дневник"
            textSize = 14f
            setTextColor(muted)
            setPadding(dp(20), 0, dp(20), dp(18))
        }
        body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(8), dp(16), dp(12))
        }
        val scroll = ScrollView(this).apply { addView(body) }
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(panel)
            gravity = Gravity.CENTER
        }
        listOf("День", "Расписание", "Д/З", "Оценки", "АСУ РСО").forEach { label ->
            val button = TextView(this).apply {
                text = label
                textSize = if (label == "АСУ РСО") 11f else 12f
                gravity = Gravity.CENTER
                setTextColor(if (label == current) accent else muted)
                setPadding(dp(2), dp(16), dp(2), dp(16))
                setOnClickListener {
                    current = label
                    showSection()
                    showAppNavRefresh(nav)
                }
            }
            nav.addView(button, LinearLayout.LayoutParams(0, -2, 1f))
        }
        root.addView(header)
        root.addView(subtitle)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(nav)
        setContentView(root)
        showSection()
    }

    private fun showAppNavRefresh(nav: LinearLayout) {
        for (i in 0 until nav.childCount) {
            val item = nav.getChildAt(i) as TextView
            item.setTextColor(if (item.text.toString() == current) accent else muted)
        }
    }

    private fun title(value: String) {
        body.addView(TextView(this).apply {
            text = value
            textSize = 22f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(fg)
            setPadding(0, dp(8), 0, dp(14))
        })
    }

    private fun card(heading: String, detail: String) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(panel)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        box.addView(TextView(this).apply {
            text = heading
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(fg)
        })
        box.addView(TextView(this).apply {
            text = detail
            textSize = 14f
            setTextColor(muted)
            setPadding(0, dp(6), 0, 0)
        })
        val params = LinearLayout.LayoutParams(-1, -2).apply {
            bottomMargin = dp(10)
        }
        body.addView(box, params)
    }

    private fun action(label: String, onClick: () -> Unit) {
        val button = Button(this).apply {
            text = label
            setTextColor(Color.WHITE)
            setBackgroundColor(accent)
            setOnClickListener { onClick() }
        }
        body.addView(button, LinearLayout.LayoutParams(-1, -2).apply {
            bottomMargin = dp(10)
        })
    }

    private fun showSection() {
        body.removeAllViews()
        when (current) {
            "День" -> {
                title("Сегодня")
                card("Добро пожаловать!", "Здесь будут ближайшие уроки и домашние задания.")
                card("NetSchool", "Подключение к региональному дневнику находится во вкладке «АСУ РСО».")
                action("Открыть расписание") { current = "Расписание"; showSection() }
            }
            "Расписание" -> {
                title("Расписание")
                card("Понедельник", "08:30 Английский\n09:20 Математика\n10:15 Русский язык")
                card("Вторник", "Добавь свои уроки и кабинеты.")
                action("＋ Добавить урок") { editLesson() }
                action("✎ Изменить расписание") { editLesson() }
            }
            "Д/З" -> {
                title("Домашние задания")
                card("Пока пусто", "Добавляй задания, чтобы ничего не забыть.")
                action("＋ Добавить задание") { addTask() }
            }
            "Оценки" -> {
                title("Оценки")
                card("Мои результаты", "Оценки и средний балл появятся здесь после добавления.")
                action("＋ Добавить оценку") { addGrade() }
            }
            "АСУ РСО" -> {
                title("Подключение NetSchool")
                card("Самарская область · Тольятти", "Для твоего региона используется АСУ РСО. Откроется официальный портал https://asurso.ru.")
                card("Безопасность", "Вход выполняется на официальном сайте. SchoolOS не просит присылать пароль и не сохраняет его.")
                card("Важно", "Пока это вход в портал внутри SchoolOS. Автоматический перенос оценок, расписания и Д/З в собственные вкладки ещё не включён: для него нужен разрешённый API-доступ.")
                action("Открыть АСУ РСО") {
                    startActivity(Intent(this, PortalActivity::class.java))
                }
            }
        }
    }

    private fun editLesson() {
        val fields = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
        }
        val subject = EditText(this).apply { hint = "Предмет" }
        val time = EditText(this).apply { hint = "Время, например 08:30" }
        val room = EditText(this).apply { hint = "Кабинет (необязательно)" }
        fields.addView(subject); fields.addView(time); fields.addView(room)
        AlertDialog.Builder(this).setTitle("Урок")
            .setView(fields)
            .setPositiveButton("Сохранить") { _, _ ->
                if (subject.text.isNotBlank()) {
                    card(subject.text.toString(), listOf(time.text, room.text).filter { it.isNotBlank() }.joinToString(" • "))
                }
            }
            .setNegativeButton("Отмена", null).show()
    }

    private fun addTask() {
        val input = EditText(this).apply { hint = "Например: решить № 125" }
        AlertDialog.Builder(this).setTitle("Новое задание").setView(input)
            .setPositiveButton("Добавить") { _, _ ->
                if (input.text.isNotBlank()) card(input.text.toString(), "Домашнее задание")
            }.setNegativeButton("Отмена", null).show()
    }

    private fun addGrade() {
        val fields = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), 0, dp(20), 0) }
        val subject = EditText(this).apply { hint = "Предмет" }
        val grade = EditText(this).apply { hint = "Оценка" }
        fields.addView(subject); fields.addView(grade)
        AlertDialog.Builder(this).setTitle("Новая оценка").setView(fields)
            .setPositiveButton("Сохранить") { _, _ ->
                if (subject.text.isNotBlank() && grade.text.isNotBlank()) card(subject.text.toString(), "Оценка: ${grade.text}")
            }.setNegativeButton("Отмена", null).show()
    }
}
