package com.lifesensegroup.carin.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.lifesensegroup.carin.databinding.FragmentHtmlBinding

class FragmentHtml : Fragment() {

    var htmlString: String? = null
    private var _binding: FragmentHtmlBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHtmlBinding.inflate(inflater, container, false)

        htmlString?.let {
            binding.webView.loadData(it, "text/html", "UTF-8")
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
