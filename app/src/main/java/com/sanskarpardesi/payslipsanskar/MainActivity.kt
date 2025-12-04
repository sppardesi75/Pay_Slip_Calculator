package com.sanskarpardesi.payslipsanskar


import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.sanskarpardesi.payslipsanskar.databinding.ActivityMainBinding




class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.updatePadding(top = insets.top)
            WindowInsetsCompat.CONSUMED
        }

        binding.calculateButton.setOnClickListener {
            calculatePayslip()
        }
    }

    private fun calculatePayslip() {
        val hourlyRate = binding.hourlyRateEditText.text.toString().toDoubleOrNull()
        val hoursWorked = binding.hoursWorkedEditText.text.toString().toIntOrNull()

        if (hourlyRate == null || hoursWorked == null) {
            Toast.makeText(this, "Please enter valid values", Toast.LENGTH_SHORT).show()
            return
        }

        if (hourlyRate < 55 || hourlyRate > 105) {
            Toast.makeText(this, "Hourly rate must be between $55 and $105", Toast.LENGTH_SHORT).show()
            return
        }

        if (hoursWorked > 60) {
            Toast.makeText(this, "Weekly hours cannot exceed 60", Toast.LENGTH_SHORT).show()
            return
        }

        val weeklyEarnings = calculateWeeklyEarnings(hourlyRate, hoursWorked)
        val tax = calculateTax(weeklyEarnings)
        val ei = calculateEI(weeklyEarnings)
        val cpp = calculateCPP(weeklyEarnings)
        val vacationPay = calculateVacationPay(weeklyEarnings)
        val totalPay = weeklyEarnings + vacationPay - tax - ei - cpp

        val payslipDetails = """
            Hours Worked: $hoursWorked
            Hourly Rate: $$hourlyRate
            Weekly Earnings: $$weeklyEarnings
            Tax: $$tax
            EI: $$ei
            CPP: $$cpp
            Vacation Pay: $$vacationPay
            Total Pay: $$totalPay
        """.trimIndent()

        binding.payslipTextView.text = payslipDetails
    }

    private fun calculateWeeklyEarnings(hourlyRate: Double, hoursWorked: Int): Double {
        return if (hoursWorked <= 40) {
            hourlyRate * hoursWorked
        } else {
            val regularPay = hourlyRate * 40
            val overtimePay = (hoursWorked - 40) * (hourlyRate * 2)
            regularPay + overtimePay
        }
    }

    private fun calculateTax(weeklyEarnings: Double): Double {
        return when {
            weeklyEarnings <= 2400 -> weeklyEarnings * 0.10
            weeklyEarnings <= 4800 -> weeklyEarnings * 0.18
            weeklyEarnings <= 6000 -> weeklyEarnings * 0.22
            else -> weeklyEarnings * 0.30
        }
    }

    private fun calculateEI(weeklyEarnings: Double): Double {
        return weeklyEarnings * 0.06
    }

    private fun calculateCPP(weeklyEarnings: Double): Double {
        return weeklyEarnings * 0.075
    }

    private fun calculateVacationPay(weeklyEarnings: Double): Double {
        return weeklyEarnings * 0.05
    }
}