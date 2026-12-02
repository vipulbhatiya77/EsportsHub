package com.marwadiuniversity.esportshub.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.marwadiuniversity.esportshub.data.model.Tournament
import com.marwadiuniversity.esportshub.databinding.ItemTournamentBinding

class TournamentAdapter(
    private var tournaments: List<Tournament>,
    private val onJoinClick: (Tournament) -> Unit
) : RecyclerView.Adapter<TournamentAdapter.TournamentViewHolder>() {

    class TournamentViewHolder(val binding: ItemTournamentBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TournamentViewHolder {
        val binding = ItemTournamentBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TournamentViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TournamentViewHolder, position: Int) {
        val tournament = tournaments[position]
        with(holder.binding) {
            tvCardTitle.text = tournament.title
            tvCardOrganizer.text = "by ${tournament.organizerName.ifEmpty { "Official" }}"
            tvCardPrize.text = tournament.prizePool
            tvCardEntryFee.text = tournament.entryFee
            tvCardSlots.text = "${tournament.joinedSlots} / ${tournament.maxSlots}"
            tvCardTime.text = "${tournament.matchDate} ${tournament.matchTime}"

            // Game Badge
            tvCardGameBadge.text = when (tournament.game) {
                "Valorant" -> "🎯 VALORANT"
                "Free Fire Max" -> "🔥 FREE FIRE"
                else -> "🔫 BGMI"
            }

            // Button state
            if (tournament.joinedSlots >= tournament.maxSlots) {
                btnCardJoin.text = "SLOTS FULL"
                btnCardJoin.isEnabled = false
            } else {
                btnCardJoin.text = "INITIALIZE JOIN"
                btnCardJoin.isEnabled = true
                btnCardJoin.setOnClickListener { onJoinClick(tournament) }
            }
        }
    }

    override fun getItemCount(): Int = tournaments.size

    fun updateList(newList: List<Tournament>) {
        tournaments = newList
        notifyDataSetChanged()
    }
}