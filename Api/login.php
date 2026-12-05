<?php
header('Content-Type: application/json');
session_start();
include 'include/conn.php';
include 'include/function.php';

$response = array();

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    if (isset($_POST['user_name']) && isset($_POST['password'])) {
        $user_name = strip_tags($_POST['user_name']);
        $password = strip_tags(MD5($_POST['password']));
        $userIP = strip_tags($_SERVER['REMOTE_ADDR']);
        $approve = 'N';

        $check_login = mysqli_query($conn, "SELECT * FROM usertable WHERE (mobile = '$user_name' OR email = '$user_name') AND deletestatus = '$approve'");
        
        if (mysqli_num_rows($check_login) > 0) {
            $row = mysqli_fetch_assoc($check_login);
            
            if ($password == $row['password']) {
                $get_staff_type = mysqli_query($conn, "SELECT name FROM common_master WHERE del_flag = 0 and type_id = 3 and id ='{$row['stafftype_id']}'");
                $row_staff_type = mysqli_fetch_assoc($get_staff_type);
                $usertype = $row_staff_type['name'];

                $_SESSION['user_type_id'] = $row['stafftype_id'];
                $_SESSION['user_type'] = $usertype;
                $_SESSION['user'] = $row['userid'];
                $_SESSION['mobile'] = $row['mobile'];
                $_SESSION['name'] = $row['name'];
                $_SESSION['password'] = urlencode(base64_encode(strip_tags($password)));
                $_SESSION['last_time'] = time();
                $_SESSION['login_time'] = date("h:i:s");

                mysqli_query($conn, "INSERT INTO userlog(userid, password, remark, userip, status) VALUES('$user_name', '$password', 'Login successful.', '$userIP', '1')");
                mysqli_query($conn, "UPDATE usertable SET login_status = '1' WHERE userid = '{$row['userid']}'");

                $response = array(
                    "Message" => "Login Successful",
                    "Success" => "1",
                    "UserDetails" => array(
                        "user_id" => $row['userid'],
                        "name" => $row['name'],
                        "mobile" => $row['mobile'],
                        "user_type" => $usertype
                    )
                );
            } else {
                mysqli_query($conn, "INSERT INTO userlog(userid, password, remark, userip, status) VALUES('$user_name', '$password', 'Password Mismatch.', '$userIP', '0')");
                $response = array("Message" => "Incorrect Password", "Success" => "0");
            }
        } else {
            mysqli_query($conn, "INSERT INTO userlog(userid, password, remark, userip, status) VALUES('$user_name', '$password', 'User does not exist.', '$userIP', '0')");
            $response = array("Message" => "User Not Found", "Success" => "0");
        }
    } else {
        $response = array("Message" => "Invalid Request", "Success" => "0");
    }
} else {
    $response = array("Message" => "Only POST method is allowed", "Success" => "0");
}

echo json_encode(["Response" => $response]);
?>
