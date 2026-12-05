<?php

// include 'include/conn.php';

$sql = "SELECT * FROM runningtypetable";
$sqlQuery = mysqli_query($conn, $sql);

$data = array();

if (mysqli_num_rows($sqlQuery) > 0) {
    while ($resCity = mysqli_fetch_assoc($sqlQuery)) {
        $data[] = $resCity;
    }

    $response = array(
        "Message" => "Success",
        "Success" => 1,  // Changed to integer for consistency
        "InvoiceList" => $data
    );
} else {
    $response = array(
        "Message" => "No Running Type List Found!",
        "Success" => 0
    );
}

// Sending JSON response
header('Content-Type: application/json');
echo json_encode(["Response" => $response], JSON_PRETTY_PRINT);

?>
