package com.example.bisayadictionary

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.bisayadictionary.databinding.MeaningRecyclerRowBinding

class MeaningAdapter(private var meaningList: List<Meaning>) :RecyclerView.Adapter<MeaningAdapter.MeaningViewHolder>() {
    class MeaningViewHolder (private val binding: MeaningRecyclerRowBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(meaning: Meaning){
binding.partOfSpeechTextview.text = meaning.partOfSpeech
            binding.definitionsTextview.text = meaning.definitions.joinToString("\n\n") {
                var currentIndex =  meaning.definitions.indexOf(it)
                (currentIndex+1).toString()+"."+it.definition.toString()

            }

            if(meaning.synonyms.isEmpty()) {
                binding.SynonymsTitleTextview.visibility = View.GONE
                binding.SynonymsTextview.visibility = View.GONE
            }else{
                binding.SynonymsTitleTextview.visibility = View.VISIBLE
                binding.SynonymsTextview.visibility = View.VISIBLE
                binding.SynonymsTextview.text = meaning.synonyms.joinToString (", ")

            }
            if(meaning.antonyms.isEmpty()) {
                binding.AntonymsTitleTextview.visibility = View.GONE
                binding.AntonymsTextview.visibility = View.GONE
            }else{
                binding.AntonymsTitleTextview.visibility = View.VISIBLE
                binding.AntonymsTextview.visibility = View.VISIBLE
                binding.AntonymsTextview.text = meaning.antonyms.joinToString (", ")

            }
        }




    }
    fun updateNewData(newMeaningList: List<Meaning>){
        meaningList =newMeaningList
        notifyDataSetChanged()
    }




    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MeaningViewHolder {
       val binding = MeaningRecyclerRowBinding.inflate(LayoutInflater.from(parent.context),parent,false
       )
return MeaningViewHolder(binding) }
    override fun getItemCount(): Int {
        return meaningList.size

    }

    override fun onBindViewHolder(holder: MeaningViewHolder, position: Int) {
       holder.bind(meaningList[position])
    }

}
