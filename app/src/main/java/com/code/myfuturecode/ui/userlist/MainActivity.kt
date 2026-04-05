package com.code.myfuturecode.ui.userlist

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.code.myfuturecode.R
import com.code.myfuturecode.databinding.ActivityMainBinding
import com.code.myfuturecode.utils.Resource

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: UserViewModel
    private val adapter = UserAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = DataBindingUtil.setContentView(this, R.layout.activity_main)
        viewModel = ViewModelProvider(this)[UserViewModel::class.java]

        binding.lifecycleOwner = this
        binding.viewModel = viewModel

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        observeUsers()
    }

    private fun observeUsers() {
        viewModel.users.observe(this) { result ->

            when (result) {

                is Resource.Loading -> {
                    binding.recyclerView.visibility = View.GONE
                    binding.shimmerLayout.visibility = View.VISIBLE
                    binding.shimmerLayout.startShimmer()
                }

                is Resource.Success -> {
                    binding.shimmerLayout.stopShimmer()
                    binding.shimmerLayout.visibility = View.GONE

                    binding.recyclerView.visibility = View.VISIBLE

                    adapter.submitList(result.data)

                    Log.d("shashikant", "List Size: ${result.data.size}")
                }

                is Resource.Error -> {
                    binding.shimmerLayout.stopShimmer()
                    binding.shimmerLayout.visibility = View.GONE
                    binding.recyclerView.visibility = View.VISIBLE

                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()

                    Log.d("shashikant", "Error: ${result.message}")
                }
            }
        }
    }
}