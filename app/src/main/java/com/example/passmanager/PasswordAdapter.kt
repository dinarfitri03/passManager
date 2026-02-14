package com.example.passmanager

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PasswordAdapter(
    private val accountList: List<Account>,
    private val onItemClick: (Account) -> Unit
) : RecyclerView.Adapter<PasswordAdapter.ViewHolder>() {
    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvItemName: TextView = itemView.findViewById(R.id.tvItemName)
        val tvItemUsername: TextView = itemView.findViewById(R.id.tvItemUsername)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_password, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val account = accountList[position]

        holder.tvItemName.text = account.name
        holder.tvItemUsername.text = account.username

        holder.itemView.setOnClickListener {
            onItemClick(account)
        }
    }

    override fun getItemCount(): Int = accountList.size
}