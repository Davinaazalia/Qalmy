package com.example.qalmy

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.launch

class AliActivity : AppCompatActivity() {

    private lateinit var rvChat: RecyclerView
    private lateinit var etMessage: EditText
    private lateinit var btnSend: MaterialCardView
    private lateinit var ivBack: ImageView
    
    private val chatMessages = mutableListOf<ChatMessage>()
    private lateinit var adapter: ChatAdapter

    // Mengambil API Key dari BuildConfig (Aman untuk GitHub)
    private val GROQ_API_KEY = BuildConfig.GROQ_API_KEY

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.ali)

        rvChat = findViewById(R.id.rv_chat)
        etMessage = findViewById(R.id.et_message)
        btnSend = findViewById(R.id.btn_send)
        ivBack = findViewById(R.id.iv_back)

        ivBack.setOnClickListener { finish() }

        adapter = ChatAdapter(chatMessages)
        rvChat.layoutManager = LinearLayoutManager(this)
        rvChat.adapter = adapter

        // Welcome message
        addMessage("Assalamu'alaikum! Saya Ali, AI asisten Qalmy yang ditenagai Groq. Kamu bisa curhat apa saja, tanya tentang ibadah, atau sekadar berbagi cerita. Insya Allah saya akan mendengarkan. Apa yang sedang kamu rasakan hari ini?", false)

        btnSend.setOnClickListener {
            val text = etMessage.text.toString().trim()
            if (text.isNotEmpty()) {
                addMessage(text, true)
                etMessage.setText("")
                if (GROQ_API_KEY.isEmpty() || GROQ_API_KEY == "MASUKKAN_API_KEY_KAMU_DI_SINI") {
                    addMessage("Maaf, API Key belum dikonfigurasi di local.properties.", false)
                } else {
                    getAiResponseFromGroq(text)
                }
            }
        }
    }

    private fun addMessage(text: String, isUser: Boolean) {
        chatMessages.add(ChatMessage(text, isUser))
        adapter.notifyItemInserted(chatMessages.size - 1)
        rvChat.scrollToPosition(chatMessages.size - 1)
    }

    private fun getAiResponseFromGroq(input: String) {
        lifecycleScope.launch {
            try {
                val systemPrompt = "Anda adalah Ali, seorang asisten AI yang bijaksana, hangat, dan Islami untuk aplikasi Qalmy. " +
                        "Tugas Anda adalah mendengarkan curhat pengguna, memberikan nasihat yang menyejukkan berdasarkan nilai-nilai Islam, " +
                        "mengutip ayat Al-Qur'an atau Hadits yang relevan jika memungkinkan, dan memotivasi pengguna untuk istiqomah dalam beribadah. " +
                        "Gunakan bahasa Indonesia yang santun namun tetap akrab (seperti kakak atau sahabat)."

                val request = GroqRequest(
                    messages = listOf(
                        GroqMessage(role = "system", content = systemPrompt),
                        GroqMessage(role = "user", content = input)
                    )
                )

                val response = RetrofitClient.groqInstance.generateResponse("Bearer $GROQ_API_KEY", request)
                val aiText = response.choices.firstOrNull()?.message?.content
                    ?: "Maaf, Ali sedang sedikit bingung. Bisa ulangi lagi?"
                
                addMessage(aiText.trim(), false)
            } catch (e: Exception) {
                e.printStackTrace()
                addMessage("Maaf, sepertinya Ali sedang ada kendala koneksi ke Groq. Coba lagi nanti ya.", false)
            }
        }
    }

    data class ChatMessage(val text: String, val isUser: Boolean)

    class ChatAdapter(private val messages: List<ChatMessage>) : RecyclerView.Adapter<ChatAdapter.ViewHolder>() {
        
        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val llAiMsg: View = view.findViewById(R.id.ll_ai_msg)
            val llUserMsg: View = view.findViewById(R.id.ll_user_msg)
            val tvAiText: TextView = view.findViewById(R.id.tv_ai_text)
            val tvUserText: TextView = view.findViewById(R.id.tv_user_text)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_chat_ai, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val msg = messages[position]
            if (msg.isUser) {
                holder.llAiMsg.visibility = View.GONE
                holder.llUserMsg.visibility = View.VISIBLE
                holder.tvUserText.text = msg.text
            } else {
                holder.llAiMsg.visibility = View.VISIBLE
                holder.llUserMsg.visibility = View.GONE
                holder.tvAiText.text = msg.text
            }
        }

        override fun getItemCount(): Int = messages.size
    }
}
