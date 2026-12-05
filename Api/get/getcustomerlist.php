<?php

  include 'connection.php';

    $sql = "select distinct it.invoiceID,ct.cusId,ct.cusName,ct.cusMobile,ct.cusAddress,ct.cusGst,it.billingDate,it.billingMonth,idt.invoiceAmt,idt.invoiceTtlAmt,it.invType,bdt.currentBalance,bdt.BalanceAmount from InvoiceTable it
                inner join InvoiceDetailTable idt on it.invoiceID = idt.invoiceID
                inner join CustomerTable ct on it.cusId = ct.cusId
                inner join BalanceDepositTable bdt on bdt.invoiceID = it.invoiceID ORDER by it.invoiceID DESC";
    $sqlQuery = mysqli_query($conn, $sql);

    $mainArray = array();

    if(mysqli_num_rows($sqlQuery) > 0 ){
        $data = array();
        while($resCity = mysqli_fetch_assoc($sqlQuery)){
            $data[] = $resCity;
        }
        
    $response = array(
          "Message" => "Success",
          "Success" => "1",
          "InvoiceList" => $data
    );
    // echo '{"data": '.json_encode($response).'"success": true}';
     echo '{"Response": '.json_encode($response).'}';
    }else{
        // echo '{"data": '.json_encode($data).' "success": false}';
        $response = array(
          "Message" => "No Customer List̥ Found!",
          "Success" => "0"
          );
    echo '{"Response": '.json_encode($response).'}';
    }
?>
