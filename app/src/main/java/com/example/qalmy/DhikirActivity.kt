package com.example.qalmy

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class DhikirActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.dhikir)

        findViewById<ImageView>(R.id.iv_back).setOnClickListener {
            finish()
        }

        val dhikirList = listOf(
            Dhikir("Kalima Tawheed", "لَا إِلٰهَ إِلَّا اللهُ مُحَمَّدٌ رَسُولُ اللهِ", "La ilaha illallahu Muhammadur Rasulullah", "There is no God but Allah, Muhammad is the messenger of Allah"),
            Dhikir("Istighfar", "أَسْتَغْفِرُ اللّٰهَ", "Astaghfirullah", "I seek forgiveness from Allah"),
            Dhikir("Salawat", "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ", "Allahumma salli 'ala Muhammadin wa 'ala ali Muhammadin", "O Allah, send prayers upon Muhammad and upon the family of Muhammad"),
            Dhikir("La hawla wa la quwata illa billah", "لَا حَوْلَ وَلَا قُوَّةَ إِلَّA بِاللّٰهِ", "La hawla wa la quwwata illa billah", "There is no power nor strength except by Allah"),
            Dhikir("Dua on Laylatul Qadr", "اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي", "Allahumma innaka 'afuwwun tuhibbul 'afwa fa'fu 'anni", "O Allah, You are forgiving and You love forgiveness, so forgive me"),
            Dhikir("Hasbunallah wa ni'mal wakeel", "حَسْبُنَا اللّٰهُ وَنِعْمَ الْوَكِيلُ", "Hasbunallahu wa ni'mal wakeel", "Sufficient for us is Allah, and [He is] the best Disposer of affairs"),
            Dhikir("La ilaha illahu wahdahu la sharikalah", "لَا إِلٰهَ إِلَّا اللّٰهُ وَحْدَهُ لَا شَرِيكَ لَهُ", "La ilaha illallahu wahdahu la sharika lahu", "There is no god but Allah, alone, without partner"),
            Dhikir("Rabbana ateena", "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ", "Rabbana atina fid-dunya hasanatan wa fil-akhirati hasanatan waqina 'adhaban-nar", "Our Lord, give us in this world [that which is] good and in the Hereafter [that which is] good and protect us from the punishment of the Fire"),
            Dhikir("Allahumma a'inni 'ala dhikrika", "اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ وَشُكْرِكَ وَحُسْنِ عِبَادَتِكَ", "Allahumma a'inni 'ala dhikrika wa shukrika wa husni 'ibadatika", "O Allah, help me in remembering You, in giving thanks to You, and in worshipping You in the best manner"),
            Dhikir("Subhaanallah", "سُبْحَانَ اللّٰهِ", "Subhanallah", "Glory be to Allah"),
            Dhikir("Alhamdulillah", "الْحَمْدُ لِلّٰهِ", "Alhamdulillah", "Praise be to Allah"),
            Dhikir("Allahu Akbar", "اللّٰهُ أَكْبَرُ", "Allahu Akbar", "Allah is the Greatest"),
            Dhikir("Bismillahil ladhi", "بِسْمِ اللّٰهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ", "Bismillahilladhi la yadurru ma'asmihi shay'un fil-ardi wa la fis-sama'i wa huwas-sami'ul-'alim", "In the Name of Allah with Whose Name nothing can cause harm in the earth nor in the heavens, and He is the All-Hearing, the All-Knowing"),
            Dhikir("A'udhu bi kalimatillaahi at-taammaati min sharri ma khalaq.", "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ", "A'udhu bi kalimatillahit-tammati min sharri ma khalaq", "I seek refuge in the perfect words of Allah from the evil of what He has created"),
            Dhikir("La ilaaha illa antal Malikul Haqqul Mubin", "لَا إِلٰهَ إِلَّا اللّٰهُ الْمَلِكُ الْحَقُّ الْمُبِينُ", "La ilaha illallahul-Malikul-Haqqul-Mubin", "There is no god but Allah, the King, the Plain Truth"),
            Dhikir("Rabbana zidna ilma", "رَبِّ زِدْنِي عِلْمًا", "Rabbi zidni 'ilma", "My Lord, increase me in knowledge"),
            Dhikir("Inna ma'al usri yusra", "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا", "Fa inna ma'al 'usri yusra", "For indeed, with hardship [will be] ease"),
            Dhikir("Amanna wa saddaqna", "آمَنَّا وَصَدَّقْنَا", "Amanna wa saddaqna", "We believe and we confirm")
        )

        val recyclerView = findViewById<RecyclerView>(R.id.rv_dhikir_list)
        val adapter = DhikirAdapter(dhikirList) { selectedDhikir ->
            val intent = Intent(this, CountActivity::class.java)
            intent.putExtra("dhikir", selectedDhikir)
            startActivity(intent)
        }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // Setup Search
        val etSearch = findViewById<EditText>(R.id.et_search)
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                adapter.filter(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Setup Sort
        findViewById<android.view.View>(R.id.btn_sort).setOnClickListener {
            adapter.sortList()
        }
    }
}