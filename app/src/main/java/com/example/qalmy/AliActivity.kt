package com.example.qalmy

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView

class AliActivity : AppCompatActivity() {

    private lateinit var rvChat: RecyclerView
    private lateinit var etMessage: EditText
    private lateinit var btnSend: MaterialCardView
    private lateinit var ivBack: ImageView
    
    private val chatMessages = mutableListOf<ChatMessage>()
    private lateinit var adapter: ChatAdapter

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
        addMessage("Halo! Saya Ali, AI asisten Qalmy. Kamu bisa curhat apa saja atau tanya cara pakai aplikasi ini. Ada yang bisa saya bantu?", false)

        btnSend.setOnClickListener {
            val text = etMessage.text.toString().trim()
            if (text.isNotEmpty()) {
                addMessage(text, true)
                etMessage.setText("")
                
                // Simulate AI Response
                rvChat.postDelayed({
                    val response = getAiResponse(text)
                    addMessage(response, false)
                }, 1000)
            }
        }
    }

    private fun addMessage(text: String, isUser: Boolean) {
        chatMessages.add(ChatMessage(text, isUser))
        adapter.notifyItemInserted(chatMessages.size - 1)
        rvChat.scrollToPosition(chatMessages.size - 1)
    }

    private fun getAiResponse(input: String): String {
        val lowInput = input.lowercase()
        return when {
            lowInput.contains("cara") || lowInput.contains("pakai") || lowInput.contains("bagaimana") -> 
                "Untuk menggunakan Qalmy, kamu bisa mulai dengan menambah rutinitas harian seperti Dzikir atau Kebiasaan (Habit) melalui tombol + di halaman utama. Jangan lupa pantau progresmu setiap hari ya!"
            lowInput.contains("sedih") || lowInput.contains("capek") || lowInput.contains("lelah") ->
                "Saya mengerti perasaanmu. Ingatlah bahwa Allah tidak membebani seseorang melainkan sesuai dengan kesanggupannya. Cobalah beristirahat sejenak dan berdzikir untuk menenangkan hati."
            lowInput.contains("dzikir") ->
                "Dzikir adalah cara terbaik untuk mengingat Allah. Di Qalmy, kamu bisa memilih berbagai bacaan dzikir dan menghitungnya langsung di aplikasi."
            else -> "Terima kasih sudah berbagi. Saya di sini untuk mendengarkan dan membantumu menjadi pribadi yang lebih baik setiap harinya. Ada hal lain yang ingin kamu ceritakan?"
        }
    }

    data class ChatMessage(val text: String, val isUser: Boolean)

    inner class ChatAdapter(private val messages: List<ChatMessage>) : RecyclerView.Adapter<ChatAdapter.ViewHolder>() {
        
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
