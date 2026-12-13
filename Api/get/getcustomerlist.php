<?php
http_response_code(403);
header('Content-Type: application/json');
echo json_encode(["Message" => "Forbidden", "Success" => 0]);
exit;
