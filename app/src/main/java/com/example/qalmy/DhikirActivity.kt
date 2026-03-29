package com.example.qalmy

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ImageView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class DhikirActivity : AppCompatActivity() {

    private val countLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            setResult(Activity.RESULT_OK, result.data)
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.dhikir)

        findViewById<ImageView>(R.id.iv_back).setOnClickListener {
            finish()
        }

        val dhikirList = listOf(
            Dhikir("Kalimat Tauhid", "لَا إِلٰهَ إِلَّا اللهُ مُحَمَّدٌ رَسُولُ اللهِ", "La ilaha illallahu Muhammadur Rasulullah", "Tiada Tuhan selain Allah, Muhammad adalah utusan Allah"),
            Dhikir("Istighfar", "أَسْتَغْفِرُ اللّٰهَ", "Astaghfirullah", "Aku memohon ampun kepada Allah"),
            Dhikir("Shalawat", "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ", "Allahumma salli 'ala Muhammadin wa 'ala ali Muhammadin", "Ya Allah, limpahkanlah rahmat kepada Nabi Muhammad dan keluarga Nabi Muhammad"),
            Dhikir("Hauqalah", "لَا حَوْلَ وَلَا قُوَّةَ إِلَّA بِاللّٰهِ", "La hawla wa la quwwata illa billah", "Tiada daya dan upaya kecuali dengan kekuatan Allah"),
            Dhikir("Doa Lailatul Qadar", "اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُw الْعَفْوَ فَاعْفُ عَنِّي", "Allahumma innaka 'afuwwun tuhibbul 'afwa fa'fu 'anni", "Ya Allah, Engkau Maha Pengampun dan menyukai ampunan, maka ampunilah aku"),
            Dhikir("Hasbunallah", "حَسْبُنَا اللّٰهُ وَنِعْمَ الْوَكِيلُ", "Hasbunallahu wa ni'mal wakeel", "Cukuplah Allah bagi kami dan Dia adalah sebaik-baik pelindung"),
            Dhikir("Tahlil Lengkap", "لَا إِلٰهَ إِلَّا اللّٰهُ وَحْدَهُ لَا شَرِيكَ لَهُ", "La ilaha illallahu wahdahu la sharika lahu", "Tiada Tuhan selain Allah, Yang Maha Esa, tiada sekutu bagi-Nya"),
            Dhikir("Sapu Jagat", "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ", "Rabbana atina fid-dunya hasanatan wa fil-akhirati hasanatan waqina 'adhaban-nar", "Ya Tuhan kami, berilah kami kebaikan di dunia dan kebaikan di akhirat dan peliharalah kami dari siksa neraka"),
            Dhikir("Dzikir Pagi/Petang", "اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ وَشُكْرِكَ وَحُسْنِ عِبَادَتِكَ", "Allahumma a'inni 'ala dhikrika wa shukrika wa husni 'ibadatika", "Ya Allah, bantulah aku untuk mengingat-Mu, bersyukur kepada-Mu, dan beribadah dengan baik kepada-Mu"),
            Dhikir("Tasbih", "سُبْحَانَ اللّٰهِ", "Subhanallah", "Maha Suci Allah"),
            Dhikir("Tahmid", "الْحَمْدُ لِلّٰهِ", "Alhamdulillah", "Segala puji bagi Allah"),
            Dhikir("Takbir", "اللّٰهُ أَكْبَرُ", "Allahu Akbar", "Allah Maha Besar"),
            Dhikir("Doa Perlindungan", "بِسْمِ اللّٰهِ الَّذِي لَا يَضURُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ", "Bismillahilladhi la yadurru ma'asmihi shay'un fil-ardi wa la fis-sama'i wa huwas-sami'ul-'alim", "Dengan nama Allah yang bila disebut, segala sesuatu di bumi dan langit tidak akan berbahaya"),
            Dhikir("Ta'awudz", "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ", "A'udhu bi kalimatillahit-tammati min sharri ma khalaq", "Aku berlindung dengan kalimat Allah yang sempurna dari kejahatan makhluk-Nya"),
            Dhikir("Dzikir Kebenaran", "لَا إِلٰهَ إِلَّا اللّٰهُ الْمَلِكُ الْحَقُّ الْمُبِينُ", "La ilaha illallahul-Malikul-Haqqul-Mubin", "Tiada Tuhan selain Allah, Tuhan Yang Maha Benar dan Nyata"),
            Dhikir("Doa Tambah Ilmu", "رَبِّ زِدْنِي عِلْمًا", "Rabbi zidni 'ilma", "Ya Tuhanku, tambahkanlah kepadaku ilmu pengetahuan"),
            Dhikir("Optimisme", "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا", "Fa inna ma'al 'usri yusra", "Karena sesungguhnya sesudah kesulitan itu ada kemudahan"),
            Dhikir("Iman & Tasdiq", "آمَنَّا وَصَدَّقْنَا", "Amanna wa saddaqna", "Kami beriman dan kami membenarkan")
        )

        val recyclerView = findViewById<RecyclerView>(R.id.rv_dhikir_list)
        val adapter = DhikirAdapter(dhikirList) { selectedDhikir ->
            val intent = Intent(this, CountActivity::class.java)
            intent.putExtra("dhikir", selectedDhikir)
            countLauncher.launch(intent)
        }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        val etSearch = findViewById<EditText>(R.id.et_search)
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                adapter.filter(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        findViewById<android.view.View>(R.id.btn_sort).setOnClickListener {
            adapter.sortList()
        }
    }
}
