package com.marwadiuniversity.esportshub.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.marwadiuniversity.esportshub.R
import com.marwadiuniversity.esportshub.data.model.User
import com.marwadiuniversity.esportshub.databinding.ItemUserBinding

class UserAdapter(
    private var users: List<User>,
    private val onBanToggleClick: (User) -> Unit
) : RecyclerView.Adapter<UserAdapter.UserViewHolder>() {

    class UserViewHolder(val binding: ItemUserBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val binding = ItemUserBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return UserViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = users[position]
        val context = holder.itemView.context

        with(holder.binding) {
            tvUserItemName.text = user.name.ifEmpty { user.email.substringBefore("@") }
            tvUserItemEmail.text = user.email
            tvUserRoleBadge.text = user.role.uppercase()

            // Ban Button UI
            if (user.role == "super_admin") {
                btnBanToggle.text = "SUPER"
                btnBanToggle.isEnabled = false
                btnBanToggle.setTextColor(context.resources.getColor(R.color.orange, null))
            } else {
                btnBanToggle.isEnabled = true
                if (user.isVerified) { // We can use isVerified or dedicated isBanned flag
                    btnBanToggle.text = "BAN"
                    btnBanToggle.setTextColor(context.resources.getColor(R.color.red, null))
                } else {
                    btnBanToggle.text = "UNBAN"
                    btnBanToggle.setTextColor(context.resources.getColor(R.color.green, null))
                }

                btnBanToggle.setOnClickListener {
                    onBanToggleClick(user)
                }
            }
        }
    }

    override fun getItemCount(): Int = users.size

    fun updateList(newList: List<User>) {
        users = newList
        notifyDataSetChanged()
    }
}