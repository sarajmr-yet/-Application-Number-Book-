<?php
header("Content-Type: application/json");
header("Access-Control-Allow-Origin: *");
require_once __DIR__ . '/../service/ContactService.php';

if (!isset($_GET['keyword'])) { echo json_encode([]); exit; }
$service = new ContactService();
echo json_encode($service->search($_GET['keyword']));
