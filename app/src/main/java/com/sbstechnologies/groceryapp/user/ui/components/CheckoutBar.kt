package com.sbstechnologies.groceryapp.user.ui.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import com.sbstechnologies.groceryapp.user.ui.screens.CheckoutStep
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen


@Composable
fun CheckoutProgressBar(currentStep: com.sbstechnologies.groceryapp.user.ui.screens.CheckoutStep) {

    val steps = listOf(

        CheckoutStep.Coupon to "Coupon",
        CheckoutStep.Summary to "Summary",
        CheckoutStep.Payment to "Payment",
        CheckoutStep.Success to "Success",
//        CheckoutStep.Processing to "Confirmed"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .height(70.dp)
            .padding(vertical = 14.dp, horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { index, (step, label) ->
            val currentIndex = steps.indexOfFirst { it.first == currentStep }
            val isActiveOrPassed = index <= currentIndex
            val isCurrent = step == currentStep
            val activeColor =
                _root_ide_package_.com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen
            val inactiveColor = Color(0xFF6C757D)

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .background(
                            color = if (isActiveOrPassed) activeColor else Color.White,
                            shape = RoundedCornerShape(13.dp)
                        )
                        .then(
                            if (!isActiveOrPassed) Modifier.border(1.dp,Color.Black, RoundedCornerShape(13.dp))
                            else  Modifier.border(1.dp,Color.White, RoundedCornerShape(13.dp))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = (index + 1).toString(),
                        color = if (isActiveOrPassed) Color.White else inactiveColor,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = label,
                    color = Color.Black,
                    fontSize = 8.sp,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                )
            }

            if (index < steps.lastIndex) {
                val nextStepPassed = (index + 1) <= currentIndex

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                        .padding(bottom = 26.dp)
                        .height(2.dp)
                        .background(
                            color = if (nextStepPassed) activeColor else Color.Black,
                            shape = RoundedCornerShape(1.5.dp)
                        )
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Checkout Progress States")
@Composable
fun ProgressBarPreview()
{
    Column(
        modifier = Modifier
            .padding(vertical = 16.dp)
    ) {


        Spacer(modifier = Modifier.height(20.dp))

        _root_ide_package_.com.sbstechnologies.groceryapp.user.ui.components.CheckoutProgressBar(
            currentStep = _root_ide_package_.com.sbstechnologies.groceryapp.user.ui.screens.CheckoutStep.Summary
        )

        Spacer(modifier = Modifier.height(20.dp))

        _root_ide_package_.com.sbstechnologies.groceryapp.user.ui.components.CheckoutProgressBar(
            currentStep = _root_ide_package_.com.sbstechnologies.groceryapp.user.ui.screens.CheckoutStep.Payment
        )
    }
}
