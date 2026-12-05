<?php
include 'connection.php'; // Ensure database connection

header("Content-Type: application/json");

if ($_SERVER["REQUEST_METHOD"] == "POST") {
    $cus_name = isset($_POST['cus_name']) ? trim($_POST['cus_name']) : "";
    $mobile_number = isset($_POST['mobile_number']) ? trim($_POST['mobile_number']) : "";
    $address = isset($_POST['address']) ? trim($_POST['address']) : "";

    if (!empty($cus_name) && !empty($mobile_number) && !empty($address)) {
        $query = "INSERT INTO customertable (name, mobile_number, address) VALUES (?, ?, ?)";
        $stmt = mysqli_prepare($conn, $query);
        mysqli_stmt_bind_param($stmt, "sss", $cus_name, $mobile_number, $address);

        if (mysqli_stmt_execute($stmt)) {
            $response = array(
                "Message" => "Customer Added Successfully!",
                "Success" => "1"
            );
        } else {
            $response = array(
                "Message" => "Failed to Add Customer!",
                "Success" => "0"
            );
        }

        mysqli_stmt_close($stmt);
    } else {
        $response = array(
            "Message" => "Customer Details are Required!",
            "Success" => "0"
        );
    }
} else {
    $response = array(
        "Message" => "Invalid Request Method!",
        "Success" => "0"
    );
}

echo json_encode(["Response" => $response]);
?>
