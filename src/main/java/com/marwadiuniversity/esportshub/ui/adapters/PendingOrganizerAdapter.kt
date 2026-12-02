package com.marwadiuniversity.esportshub.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.marwadiuniversity.esportshub.data.model.User
import com.marwadiuniversity.esportshub.databinding.ItemPendingOrganizerBinding

class PendingOrganizerAdapter(
    private var organizers: List<User>,
    private val onApproveClick: (User) -> Unit
) : RecyclerView.Adapter<PendingOrganizerAdapter.PendingViewHolder>() {

    class PendingViewHolder(val binding: ItemPendingOrganizerBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PendingViewHolder {
        val binding = ItemPendingOrganizerBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PendingViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PendingViewHolder, position: Int) {
        val user = organizers[position]
        with(holder.binding) {
            tvPendingOrgName.text = user.orgName.ifEmpty { "Independent Organizer" }
            tvPendingOwner.text = "Owner: ${user.name.ifEmpty { "N/A" }}"
            tvPendingContact.text = "Email: ${user.email} | Phone: ${user.phone.ifEmpty { "N/A" }}"

            btnApproveOrg.setOnClickListener {
                onApproveClick(user)
            }
        }
    }

    override fun getItemCount(): Int = organizers.size

    fun updateList(newList: List<User>) {
        organizers = newList
        notifyDataSetChanged()
    }
}