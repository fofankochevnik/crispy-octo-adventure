package com.zte.wifihacker

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.zte.wifihacker.databinding.ItemNetworkBinding

class NetworkAdapter(
    private val networkList: List<SchoolMode.NetworkInfo>,
    private val onNetworkClick: (SchoolMode.NetworkInfo) -> Unit
) : RecyclerView.Adapter<NetworkAdapter.NetworkViewHolder>() {

    inner class NetworkViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val binding: ItemNetworkBinding = ItemNetworkBinding.bind(itemView)

        fun bind(networkInfo: SchoolMode.NetworkInfo) {
            binding.tvSignal.text = networkInfo.getSignalString()
            binding.tvSsid.text = networkInfo.ssid
            binding.tvChannel.text = "Ch: ${networkInfo.channel}"
            binding.tvBssid.text = networkInfo.bssid

            // Update status based on PMKID
            if (networkInfo.pmkid != null) {
                binding.tvStatus.text = "✅ PMKID"
                binding.tvStatus.setTextColor(itemView.context.getColor(android.R.color.holo_green_light))
            } else {
                binding.tvStatus.text = "🔒"
                binding.tvStatus.setTextColor(itemView.context.getColor(android.R.color.darker_gray))
            }

            binding.btnAttackNetwork.setOnClickListener {
                onNetworkClick(networkInfo)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NetworkViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(com.zte.wifihacker.R.layout.item_network, parent, false)
        return NetworkViewHolder(view)
    }

    override fun onBindViewHolder(holder: NetworkViewHolder, position: Int) {
        holder.bind(networkList[position])
    }

    override fun getItemCount(): Int = networkList.size

    fun updateList(newList: List<SchoolMode.NetworkInfo>) {
        networkList.clear()
        networkList.addAll(newList)
        notifyDataSetChanged()
    }

    fun removeByBssid(bssid: String) {
        val index = networkList.indexOfFirst { it.bssid == bssid }
        if (index != -1) {
            networkList.removeAt(index)
            notifyItemRemoved(index)
        }
    }

    fun notifyPmkidFound(bssid: String) {
        val index = networkList.indexOfFirst { it.bssid == bssid }
        if (index != -1) {
            networkList[index].pmkid = "00:11:22:33:44:55:66:77:88:99:00:11:22:33:44:55:66:77:88:99:00:11:22:33:44:55:66:77:88:99:00:11"
            notifyItemChanged(index)
        }
    }
}
