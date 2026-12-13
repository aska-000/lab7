package com.example.lab7

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class RoomAdapter(
    private val rooms: List<HotelManager.Room>,
    private val onItemLongClick: (HotelManager.Room) -> Unit
) : RecyclerView.Adapter<RoomAdapter.RoomViewHolder>() {

    class RoomViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNumber: TextView = view.findViewById(R.id.tvItemRoomNumber)
        val tvDetails: TextView = view.findViewById(R.id.tvItemRoomDetails)
        val tvStatus: TextView = view.findViewById(R.id.tvItemRoomStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RoomViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_room, parent, false)
        return RoomViewHolder(view)
    }

    override fun onBindViewHolder(holder: RoomViewHolder, position: Int) {
        val room = rooms[position]
        holder.tvNumber.text = "Номер ${room.number}"
        holder.tvDetails.text = "Этаж: ${room.floor}  Тип: ${room.type}  Цена: ${room.price} ${HotelManager.currency}"

        val status = if (room.isBooked) "Забронирован" else "Свободен"
        holder.tvStatus.text = "Статус: $status"

        holder.itemView.setOnLongClickListener {
            onItemLongClick(room)
            true
        }
    }

    override fun getItemCount() = rooms.size
}