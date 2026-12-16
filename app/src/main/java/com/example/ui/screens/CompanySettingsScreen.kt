package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CompanyProfile
import com.example.data.model.IndianStates
import com.example.ui.theme.Slate700
import com.example.ui.theme.TallyNavy

@Composable
fun CompanySettingsScreen(
    company: CompanyProfile?,
    onSaveCompany: (CompanyProfile) -> Unit
) {
    val comp = company ?: CompanyProfile()

    var companyName by remember(comp) { mutableStateOf(comp.companyName) }
    var tradeName by remember(comp) { mutableStateOf(comp.tradeName) }
    var gstin by remember(comp) { mutableStateOf(comp.gstin) }
    var stateCode by remember(comp) { mutableStateOf(comp.stateCode) }
    var address by remember(comp) { mutableStateOf(comp.address) }
    var phone by remember(comp) { mutableStateOf(comp.phone) }
    var email by remember(comp) { mutableStateOf(comp.email) }
    var bankName by remember(comp) { mutableStateOf(comp.bankName) }
    var accountNumber by remember(comp) { mutableStateOf(comp.accountNumber) }
    var ifscCode by remember(comp) { mutableStateOf(comp.ifscCode) }
    var ewayUsername by remember(comp) { mutableStateOf(comp.ewayBillUsername) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("company_settings_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "COMPANY & GST REGISTRATION",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Slate700)
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = companyName,
                        onValueChange = { companyName = it.uppercase() },
                        label = { Text("Legal Company Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = tradeName,
                        onValueChange = { tradeName = it },
                        label = { Text("Trade Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = gstin,
                        onValueChange = {
                            gstin = it.uppercase()
                            val st = IndianStates.extractStateCodeFromGstin(gstin)
                            if (st.isNotEmpty()) stateCode = st
                        },
                        label = { Text("GSTIN (Supplier GST Number)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val stateObj = IndianStates.getStateByCode(stateCode)
                    OutlinedTextField(
                        value = stateCode,
                        onValueChange = { stateCode = it },
                        label = { Text("State Code: ${stateObj?.name ?: ""}") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Principal Place of Business") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            Text(
                text = "e-WAY BILL & BANK DETAILS",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Slate700)
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = ewayUsername,
                        onValueChange = { ewayUsername = it },
                        label = { Text("NIC e-Way Bill Username") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = bankName,
                        onValueChange = { bankName = it },
                        label = { Text("Bank Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = accountNumber,
                            onValueChange = { accountNumber = it },
                            label = { Text("Account Number") },
                            modifier = Modifier.weight(1.2f)
                        )
                        OutlinedTextField(
                            value = ifscCode,
                            onValueChange = { ifscCode = it.uppercase() },
                            label = { Text("IFSC Code") },
                            modifier = Modifier.weight(0.8f)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val stObj = IndianStates.getStateByCode(stateCode)
                            val updated = comp.copy(
                                companyName = companyName,
                                tradeName = tradeName,
                                gstin = gstin,
                                stateCode = stateCode,
                                stateName = stObj?.name ?: "State $stateCode",
                                address = address,
                                phone = phone,
                                email = email,
                                bankName = bankName,
                                accountNumber = accountNumber,
                                ifscCode = ifscCode,
                                ewayBillUsername = ewayUsername
                            )
                            onSaveCompany(updated)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TallyNavy),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Company Profile")
                    }
                }
            }
        }
    }
}
