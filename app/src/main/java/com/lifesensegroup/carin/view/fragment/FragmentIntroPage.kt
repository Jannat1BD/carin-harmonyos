package com.lifesensegroup.carin.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.lifesensegroup.carin.databinding.FragmentIntroPageBinding

class FragmentIntroPage : Fragment() {

    var title: String = ""

    private var _binding: FragmentIntroPageBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentIntroPageBinding.inflate(inflater, container, false)

        // Set the title
        binding.tvTitle.text = title

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
