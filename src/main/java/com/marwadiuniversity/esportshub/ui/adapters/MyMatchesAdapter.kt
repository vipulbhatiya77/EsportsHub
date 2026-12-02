package com.marwadiuniversity.esportshub.ui.adapters

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.marwadiuniversity.esportshub.data.model.Registration
import com.marwadiuniversity.esportshub.databinding.ItemMyMatchBinding

class MyMatchesAdapter(
    private var registrations: List<Registration>
) : RecyclerView.Adapter<MyMatchesAdapter.MyMatchViewHolder>() {

    class MyMatchViewHolder(val binding: ItemMyMatchBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyMatchViewHolder {
        val binding = ItemMyMatchBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MyMatchViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MyMatchViewHolder, position: Int) {
        val reg = registrations[position]
        val context = holder.itemView.context

        with(holder.binding) {
            tvMyMatchTitle.text = reg.tournamentTitle
            tvMyMatchTeam.text = "Team: ${reg.teamName}"
            tvMyMatchSchedule.text = "📅 ${reg.matchDate} ${reg.matchTime}"

            tvMyMatchGameBadge.text = when (reg.game) {
                "Valorant" -> "🎯 Valorant"
                "Free Fire Max" -> "🔥 Free Fire"
                else -> "🔫 BGMI"
            }

            // Room ID & Pass Logic
            if (reg.roomId.isNotEmpty()) {
                layoutRoomCredentials.visibility = View.VISIBLE
                tvRoomPendingNotice.visibility = View.GONE
                tvRoomId.text = "Room ID: ${reg.roomId}"
                tvRoomPassword.text = "Pass: ${reg.roomPassword}"

                // Tap Room ID to copy
                tvRoomId.setOnClickListener {
                    copyToClipboard(context, "Room ID", reg.roomId)
                }

                // Tap Password to copy
                tvRoomPassword.setOnClickListener {
                    copyToClipboard(context, "Room Password", reg.roomPassword)
                }
            } else {
                layoutRoomCredentials.visibility = View.GONE
                tvRoomPendingNotice.visibility = View.VISIBLE
            }
        }
    }

    private fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(label, text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "$label copied to clipboard!", Toast.LENGTH_SHORT).show()
    }

    override fun getItemCount(): Int = registrations.size

    fun updateList(newList: List<Registration>) {
        registrations = newList
        notifyDataSetChanged()
    }
}