package com.marwadiuniversity.esportshub.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.marwadiuniversity.esportshub.data.model.Tournament
import com.marwadiuniversity.esportshub.databinding.ItemOrganizerEventBinding

class OrganizerEventAdapter(
    private var events: List<Tournament>,
    private val onUpdateRoomClick: (Tournament) -> Unit
) : RecyclerView.Adapter<OrganizerEventAdapter.EventViewHolder>() {

    class EventViewHolder(val binding: ItemOrganizerEventBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val binding = ItemOrganizerEventBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return EventViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        val tournament = events[position]
        with(holder.binding) {
            tvOrgEventTitle.text = tournament.title
            tvOrgSlotsCount.text = "Joined: ${tournament.joinedSlots} / ${tournament.maxSlots} Teams"
            tvOrgSchedule.text = "📅 ${tournament.matchDate} ${tournament.matchTime}"

            tvOrgGameBadge.text = when (tournament.game) {
                "Valorant" -> "🎯 Valorant"
                "Free Fire Max" -> "🔥 Free Fire"
                else -> "🔫 BGMI"
            }

            if (tournament.roomId.isNotEmpty()) {
                tvOrgRoomSummary.text = "Room ID: ${tournament.roomId} | Pass: ${tournament.roomPassword}"
                tvOrgRoomSummary.setTextColor(root.context.resources.getColor(android.R.color.white, null))
            } else {
                tvOrgRoomSummary.text = "Room ID: Not shared yet"
                tvOrgRoomSummary.setTextColor(root.context.resources.getColor(com.marwadiuniversity.esportshub.R.color.text_grey, null))
            }

            btnOrgUpdateRoom.setOnClickListener {
                onUpdateRoomClick(tournament)
            }
        }
    }

    override fun getItemCount(): Int = events.size

    fun updateList(newList: List<Tournament>) {
        events = newList
        notifyDataSetChanged()
    }
}