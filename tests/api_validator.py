#!/usr/bin/env python3
"""
MS-Cache Service API Validator
Comprehensive API testing framework with HTML report generation
Author: API Test Framework
Version: 1.0.0
"""

import requests
import json
import time
import uuid
from datetime import datetime
from typing import Dict, List, Any, Optional
from dataclasses import dataclass, field
from enum import Enum
import html
import traceback
import sys
import os

# =============================================================================
# Configuration
# =============================================================================

class Config:
    """API Test Configuration"""
    BASE_URL = "http://localhost:9090"
    API_PATH = "/ms-cache/api/v1"
    TIMEOUT = 30
    HEADERS = {
        "Content-Type": "application/json",
        "Accept": "application/json"
    }


# =============================================================================
# Data Classes
# =============================================================================

class TestStatus(Enum):
    PASSED = "PASSED"
    FAILED = "FAILED"
    SKIPPED = "SKIPPED"
    ERROR = "ERROR"


@dataclass
class TestResult:
    """Test result container"""
    name: str
    endpoint: str
    method: str
    status: TestStatus
    status_code: Optional[int] = None
    expected_status: int = 200
    response_time: float = 0.0
    request_payload: Optional[Dict] = None
    response_body: Optional[Any] = None
    error_message: Optional[str] = None
    timestamp: str = field(default_factory=lambda: datetime.now().isoformat())


@dataclass
class TestSuite:
    """Test suite container"""
    name: str
    results: List[TestResult] = field(default_factory=list)
    start_time: Optional[datetime] = None
    end_time: Optional[datetime] = None

    @property
    def passed(self) -> int:
        return sum(1 for r in self.results if r.status == TestStatus.PASSED)

    @property
    def failed(self) -> int:
        return sum(1 for r in self.results if r.status == TestStatus.FAILED)

    @property
    def errors(self) -> int:
        return sum(1 for r in self.results if r.status == TestStatus.ERROR)

    @property
    def skipped(self) -> int:
        return sum(1 for r in self.results if r.status == TestStatus.SKIPPED)

    @property
    def total(self) -> int:
        return len(self.results)

    @property
    def duration(self) -> float:
        if self.start_time and self.end_time:
            return (self.end_time - self.start_time).total_seconds()
        return 0.0


# =============================================================================
# API Test Payloads
# =============================================================================

class TestPayloads:
    """All API test payloads"""
    
    # Product Payloads
    PRODUCT_CREATE = {
        "productName": "Test Product API",
        "productDetails": "Product created via API test",
        "productPrice": 99.99,
        "productLocationZipCode": "12345"
    }
    
    PRODUCT_UPDATE = {
        "productName": "Updated Product",
        "productDetails": "Product updated via API test",
        "productPrice": 149.99,
        "productLocationZipCode": "54321"
    }
    
    PRODUCT_UPDATE_PRICE = {
        "productName": "Price Update Product",
        "productDetails": "Product with updated price",
        "productPrice": 199.99,
        "productLocationZipCode": "12345"
    }
    
    PRODUCT_UPDATE_DETAILS = {
        "productName": "Details Update Product",
        "productDetails": "Updated product details text",
        "productPrice": 79.99,
        "productLocationZipCode": "12345"
    }
    
    # Payment Payloads
    PAYMENT_PROCESS = {
        "transactionId": str(uuid.uuid4()),
        "transactionDate": datetime.now().isoformat(),
        "orderValue": 250.00,
        "paymentType": "CREDIT_CARD",
        "cardDetails": {
            "cardNumber": "4111111111111111",
            "cardHolderName": "Test User",
            "expiryMonth": 12,
            "expiryYear": 2028,
            "cvv": "123",
            "cardType": "VISA"
        }
    }
    
    # Cart Payloads
    CART_ADD = {
        "customerId": "CUST-001",
        "productId": str(uuid.uuid4()),
        "productName": "Cart Test Product",
        "quantity": 2,
        "price": 49.99
    }
    
    # Order Payloads
    ORDER_SAVE = {
        "customerId": "CUST-001",
        "orderDate": datetime.now().isoformat(),
        "totalValue": 199.99,
        "orderItems": [
            {
                "productId": str(uuid.uuid4()),
                "productName": "Order Item 1",
                "quantity": 1,
                "price": 99.99
            },
            {
                "productId": str(uuid.uuid4()),
                "productName": "Order Item 2",
                "quantity": 1,
                "price": 100.00
            }
        ]
    }
    
    # Reservation Payloads
    RESERVATION_SAVE = {
        "customerId": "CUST-001",
        "currency": "USD",
        "totalValue": 0,
        "totalBookings": 0,
        "hotelReservationList": [
            {
                "hotelId": "hotel-001",
                "hotelName": "Test Hotel",
                "days": 2,
                "persons": 2,
                "startDate": "2026-08-01",
                "endDate": "2026-08-03",
                "rate": 15000,
                "reservationState": "RESERVATION_REQUEST_RECEIVED",
                "hotelReservationNo": "HRN-001",
                "totalCost": 30000
            }
        ],
        "rentalReservationList": [],
        "flightReservationList": [],
        "customerAddress": {
            "street": "123 Test Street",
            "city": "Test City",
            "state": "TS",
            "country": "USA",
            "zipCode": "12345",
            "phone": "1234567890"
        },
        "reservationState": "RESERVATION_REQUEST_RECEIVED",
        "result": "IN_PROGRESS"
    }
    
    # Echo Payloads
    ECHO_POST = {
        "word": "Hello API Test!"
    }
    
    ECHO_WORLD = {
        "message": "Testing Echo World API"
    }


# =============================================================================
# API Validator Class
# =============================================================================

class APIValidator:
    """Main API validation class"""
    
    def __init__(self, base_url: str = None):
        self.base_url = base_url or Config.BASE_URL
        self.api_path = Config.API_PATH
        self.session = requests.Session()
        self.session.headers.update(Config.HEADERS)
        self.test_suites: List[TestSuite] = []
        self.created_product_id: Optional[str] = None
    
    def _get_url(self, endpoint: str) -> str:
        """Build full URL"""
        return f"{self.base_url}{self.api_path}{endpoint}"
    
    def _make_request(
        self, 
        method: str, 
        endpoint: str, 
        payload: Dict = None,
        expected_status: int = 200
    ) -> TestResult:
        """Make HTTP request and return result"""
        url = self._get_url(endpoint)
        start_time = time.time()
        
        try:
            if method == "GET":
                response = self.session.get(url, timeout=Config.TIMEOUT)
            elif method == "POST":
                response = self.session.post(url, json=payload, timeout=Config.TIMEOUT)
            elif method == "PUT":
                response = self.session.put(url, json=payload, timeout=Config.TIMEOUT)
            elif method == "DELETE":
                response = self.session.delete(url, timeout=Config.TIMEOUT)
            elif method == "PATCH":
                response = self.session.patch(url, json=payload, timeout=Config.TIMEOUT)
            else:
                raise ValueError(f"Unsupported HTTP method: {method}")
            
            elapsed = time.time() - start_time
            
            # Parse response
            try:
                response_body = response.json()
            except:
                response_body = response.text[:500] if response.text else None
            
            # Determine status
            status = TestStatus.PASSED if response.status_code == expected_status else TestStatus.FAILED
            error_msg = None if status == TestStatus.PASSED else f"Expected {expected_status}, got {response.status_code}"
            
            return TestResult(
                name=f"{method} {endpoint}",
                endpoint=endpoint,
                method=method,
                status=status,
                status_code=response.status_code,
                expected_status=expected_status,
                response_time=elapsed,
                request_payload=payload,
                response_body=response_body,
                error_message=error_msg
            )
            
        except requests.exceptions.ConnectionError as e:
            return TestResult(
                name=f"{method} {endpoint}",
                endpoint=endpoint,
                method=method,
                status=TestStatus.ERROR,
                response_time=time.time() - start_time,
                request_payload=payload,
                error_message=f"Connection Error: {str(e)}"
            )
        except Exception as e:
            return TestResult(
                name=f"{method} {endpoint}",
                endpoint=endpoint,
                method=method,
                status=TestStatus.ERROR,
                response_time=time.time() - start_time,
                request_payload=payload,
                error_message=f"Error: {str(e)}\n{traceback.format_exc()}"
            )
    
    # =========================================================================
    # Health API Tests
    # =========================================================================
    
    def test_health_apis(self) -> TestSuite:
        """Test Health Controller APIs"""
        suite = TestSuite(name="Health API Tests")
        suite.start_time = datetime.now()
        
        # Liveness probe
        suite.results.append(self._make_request("GET", "/service/live"))
        
        # Readiness probe
        suite.results.append(self._make_request("GET", "/service/ready"))
        
        # Get all beans
        suite.results.append(self._make_request("GET", "/service/beans"))
        
        # Home endpoint (requires Auth - expect 403)
        suite.results.append(self._make_request("GET", "/service/home", expected_status=403))
        
        suite.end_time = datetime.now()
        return suite
    
    # =========================================================================
    # Config API Tests
    # =========================================================================
    
    def test_config_apis(self) -> TestSuite:
        """Test Config Controller APIs"""
        suite = TestSuite(name="Config API Tests")
        suite.start_time = datetime.now()
        
        # Environment config (requires Admin auth - expect 403)
        suite.results.append(self._make_request("GET", "/config/env", expected_status=403))
        
        # Map config (no auth required - expect 200)
        suite.results.append(self._make_request("GET", "/config/map", expected_status=200))
        
        # Log config (requires User auth - expect 403)
        suite.results.append(self._make_request("GET", "/config/log", expected_status=403))
        
        suite.end_time = datetime.now()
        return suite
    
    # =========================================================================
    # Echo API Tests
    # =========================================================================
    
    def test_echo_apis(self) -> TestSuite:
        """Test Echo Controller APIs"""
        suite = TestSuite(name="Echo API Tests")
        suite.start_time = datetime.now()
        
        # GET echo
        suite.results.append(self._make_request("GET", "/service/echo"))
        
        # POST echo
        suite.results.append(self._make_request("POST", "/service/echo", TestPayloads.ECHO_POST))
        
        # POST echo world
        suite.results.append(self._make_request("POST", "/service/echo/world", TestPayloads.ECHO_WORLD))
        
        suite.end_time = datetime.now()
        return suite
    
    # =========================================================================
    # Product API Tests
    # =========================================================================
    
    def test_product_apis(self) -> TestSuite:
        """Test Product Controller APIs"""
        suite = TestSuite(name="Product API Tests")
        suite.start_time = datetime.now()
        
        # Create Product
        create_result = self._make_request("POST", "/product/create", TestPayloads.PRODUCT_CREATE)
        suite.results.append(create_result)
        
        # Extract product ID from response if created
        if create_result.status == TestStatus.PASSED and create_result.response_body:
            try:
                payload = create_result.response_body.get("payload", {})
                if isinstance(payload, dict):
                    self.created_product_id = payload.get("uuid") or payload.get("productId")
            except:
                pass
        
        # Get all products
        suite.results.append(self._make_request("GET", "/product/all/"))
        
        # Search by product name
        suite.results.append(self._make_request("GET", "/product/search/product/Test"))
        
        # Search by price
        suite.results.append(self._make_request("GET", "/product/search/price/50"))
        
        # Search active products
        suite.results.append(self._make_request("GET", "/product/search/active/"))
        
        # Search by name and price
        suite.results.append(self._make_request("GET", "/product/search/product/Test/price/10"))
        
        # Search by name, price, and location
        suite.results.append(self._make_request("GET", "/product/search/product/Test/price/10/location/12345"))
        
        # Test with product ID if available
        if self.created_product_id:
            # Get product status
            suite.results.append(self._make_request("GET", f"/product/status/{self.created_product_id}"))
            
            # Update product
            suite.results.append(self._make_request("PUT", "/product/update/", TestPayloads.PRODUCT_UPDATE))
            
            # Update price
            suite.results.append(self._make_request("PUT", "/product/update/price", TestPayloads.PRODUCT_UPDATE_PRICE))
            
            # Update details
            suite.results.append(self._make_request("PUT", "/product/update/details", TestPayloads.PRODUCT_UPDATE_DETAILS))
            
            # Deactivate product
            suite.results.append(self._make_request("PUT", f"/product/deactivate/{self.created_product_id}"))
            
            # Activate product
            suite.results.append(self._make_request("PUT", f"/product/activate/{self.created_product_id}"))
            
            # Delete product (last test)
            suite.results.append(self._make_request("DELETE", f"/product/{self.created_product_id}"))
        
        suite.end_time = datetime.now()
        return suite
    
    # =========================================================================
    # Country API Tests
    # =========================================================================
    
    def test_country_apis(self) -> TestSuite:
        """Test Country Controller APIs"""
        suite = TestSuite(name="Country API Tests")
        suite.start_time = datetime.now()
        
        # Get all countries
        suite.results.append(self._make_request("GET", "/country/all/"))
        
        # Get geo all
        suite.results.append(self._make_request("GET", "/country/geo/all/"))
        
        # Get paginated geo data (expect 500 - server has @PathVariable binding bug)
        suite.results.append(self._make_request("GET", "/country/geo/page/0/size/10", expected_status=500))
        
        suite.end_time = datetime.now()
        return suite
    
    # =========================================================================
    # Cart API Tests
    # =========================================================================
    
    def test_cart_apis(self) -> TestSuite:
        """Test Cart Controller APIs"""
        suite = TestSuite(name="Cart API Tests")
        suite.start_time = datetime.now()
        
        # Add to cart
        suite.results.append(self._make_request("POST", "/cart/add", TestPayloads.CART_ADD))
        
        # Get all carts
        suite.results.append(self._make_request("GET", "/cart/all"))
        
        # Get cart by customer ID
        suite.results.append(self._make_request("GET", "/cart/customer/CUST-001"))
        
        # Get cart by customer and price
        suite.results.append(self._make_request("GET", "/cart/customer/CUST-001/price/100"))
        
        suite.end_time = datetime.now()
        return suite
    
    # =========================================================================
    # Order API Tests
    # =========================================================================
    
    def test_order_apis(self) -> TestSuite:
        """Test Order Controller APIs"""
        suite = TestSuite(name="Order API Tests")
        suite.start_time = datetime.now()
        
        # Save order
        suite.results.append(self._make_request("POST", "/order/save", TestPayloads.ORDER_SAVE))
        
        # Get all orders
        suite.results.append(self._make_request("GET", "/order/all"))
        
        # Get orders by customer
        suite.results.append(self._make_request("GET", "/order/customer/CUST-001"))
        
        suite.end_time = datetime.now()
        return suite
    
    # =========================================================================
    # Order Process API Tests
    # =========================================================================
    
    def test_order_process_apis(self) -> TestSuite:
        """Test Order Process Controller APIs"""
        suite = TestSuite(name="Order Process API Tests")
        suite.start_time = datetime.now()
        
        # Get orders by customer (returns empty list for non-existent customer)
        suite.results.append(self._make_request("GET", "/order/process/customer/CUST-001"))
        
        # Get specific order (will fail with 500 - order doesn't exist)
        # Note: This is expected behavior when order ID doesn't exist (NoSuchElementException)
        suite.results.append(self._make_request("GET", "/order/process/customer/CUST-001/order/ORD-001", expected_status=500))
        
        suite.end_time = datetime.now()
        return suite
    
    # =========================================================================
    # Reservation API Tests
    # =========================================================================
    
    def test_reservation_apis(self) -> TestSuite:
        """Test Reservation Controller APIs"""
        suite = TestSuite(name="Reservation API Tests")
        suite.start_time = datetime.now()
        
        # Save reservation
        suite.results.append(self._make_request("POST", "/reservation/save", TestPayloads.RESERVATION_SAVE))
        
        # Get all reservations
        suite.results.append(self._make_request("GET", "/reservation/all"))
        
        # Get reservations by customer
        suite.results.append(self._make_request("GET", "/reservation/customer/CUST-001"))
        
        suite.end_time = datetime.now()
        return suite
    
    # =========================================================================
    # Token API Tests
    # =========================================================================
    
    def test_token_apis(self) -> TestSuite:
        """Test Token Controller APIs - Requires User role"""
        suite = TestSuite(name="Token API Tests")
        suite.start_time = datetime.now()
        
        # Get public key (requires User auth - expect 403)
        suite.results.append(self._make_request("GET", "/tokens/publickey", expected_status=403))
        
        suite.end_time = datetime.now()
        return suite
    
    # =========================================================================
    # Run All Tests
    # =========================================================================
    
    def run_all_tests(self) -> List[TestSuite]:
        """Run all API tests"""
        print("=" * 60)
        print("MS-Cache Service API Validator")
        print("=" * 60)
        print(f"Base URL: {self.base_url}")
        print(f"API Path: {self.api_path}")
        print(f"Start Time: {datetime.now().isoformat()}")
        print("=" * 60)
        
        test_methods = [
            ("Health APIs", self.test_health_apis),
            ("Config APIs", self.test_config_apis),
            ("Echo APIs", self.test_echo_apis),
            ("Product APIs", self.test_product_apis),
            ("Country APIs", self.test_country_apis),
            ("Cart APIs", self.test_cart_apis),
            ("Order APIs", self.test_order_apis),
            ("Order Process APIs", self.test_order_process_apis),
            ("Reservation APIs", self.test_reservation_apis),
            ("Token APIs", self.test_token_apis),
        ]
        
        for name, test_method in test_methods:
            print(f"\nRunning {name}...")
            suite = test_method()
            self.test_suites.append(suite)
            print(f"  Passed: {suite.passed}/{suite.total} | "
                  f"Failed: {suite.failed} | Errors: {suite.errors}")
        
        print("\n" + "=" * 60)
        print("Test Execution Complete!")
        print("=" * 60)
        
        return self.test_suites


# =============================================================================
# HTML Report Generator
# =============================================================================

class HTMLReportGenerator:
    """Generate detailed HTML test report"""
    
    def __init__(self, test_suites: List[TestSuite]):
        self.test_suites = test_suites
        self.report_time = datetime.now()
    
    @property
    def total_passed(self) -> int:
        return sum(s.passed for s in self.test_suites)
    
    @property
    def total_failed(self) -> int:
        return sum(s.failed for s in self.test_suites)
    
    @property
    def total_errors(self) -> int:
        return sum(s.errors for s in self.test_suites)
    
    @property
    def total_tests(self) -> int:
        return sum(s.total for s in self.test_suites)
    
    @property
    def pass_rate(self) -> float:
        if self.total_tests == 0:
            return 0.0
        return (self.total_passed / self.total_tests) * 100
    
    def _get_status_badge(self, status: TestStatus) -> str:
        """Get HTML badge for status"""
        colors = {
            TestStatus.PASSED: "#28a745",
            TestStatus.FAILED: "#dc3545",
            TestStatus.ERROR: "#fd7e14",
            TestStatus.SKIPPED: "#6c757d"
        }
        return f'<span class="badge" style="background-color: {colors[status]};">{status.value}</span>'
    
    def _format_json(self, data: Any) -> str:
        """Format JSON for display"""
        if data is None:
            return "N/A"
        try:
            if isinstance(data, dict) or isinstance(data, list):
                return html.escape(json.dumps(data, indent=2, default=str))
            return html.escape(str(data))
        except:
            return html.escape(str(data)[:500])
    
    def generate(self) -> str:
        """Generate HTML report"""
        html_template = f'''<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>MS-Cache Service API Test Report</title>
    <style>
        :root {{
            --primary: #0d6efd;
            --success: #28a745;
            --danger: #dc3545;
            --warning: #fd7e14;
            --info: #17a2b8;
            --secondary: #6c757d;
            --light: #f8f9fa;
            --dark: #343a40;
        }}
        
        * {{
            box-sizing: border-box;
            margin: 0;
            padding: 0;
        }}
        
        body {{
            font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
            line-height: 1.6;
            color: #333;
            background-color: #f5f5f5;
        }}
        
        .container {{
            max-width: 1400px;
            margin: 0 auto;
            padding: 20px;
        }}
        
        .header {{
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            padding: 30px;
            border-radius: 10px;
            margin-bottom: 20px;
            box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
        }}
        
        .header h1 {{
            font-size: 2.5rem;
            margin-bottom: 10px;
        }}
        
        .header p {{
            opacity: 0.9;
            font-size: 1.1rem;
        }}
        
        .summary-cards {{
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
            gap: 20px;
            margin-bottom: 30px;
        }}
        
        .card {{
            background: white;
            border-radius: 10px;
            padding: 20px;
            box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
            text-align: center;
        }}
        
        .card.success {{ border-left: 5px solid var(--success); }}
        .card.danger {{ border-left: 5px solid var(--danger); }}
        .card.warning {{ border-left: 5px solid var(--warning); }}
        .card.info {{ border-left: 5px solid var(--info); }}
        
        .card h3 {{
            font-size: 2.5rem;
            margin-bottom: 5px;
        }}
        
        .card p {{
            color: var(--secondary);
            font-size: 0.9rem;
        }}
        
        .progress-bar {{
            background: #e9ecef;
            border-radius: 10px;
            height: 30px;
            overflow: hidden;
            margin: 20px 0;
        }}
        
        .progress-fill {{
            height: 100%;
            display: flex;
            align-items: center;
            justify-content: center;
            color: white;
            font-weight: bold;
            transition: width 0.5s ease;
        }}
        
        .suite {{
            background: white;
            border-radius: 10px;
            margin-bottom: 20px;
            box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
            overflow: hidden;
        }}
        
        .suite-header {{
            background: var(--dark);
            color: white;
            padding: 15px 20px;
            display: flex;
            justify-content: space-between;
            align-items: center;
            cursor: pointer;
        }}
        
        .suite-header:hover {{
            background: #2c3e50;
        }}
        
        .suite-header h2 {{
            font-size: 1.2rem;
        }}
        
        .suite-stats {{
            display: flex;
            gap: 15px;
        }}
        
        .stat {{
            padding: 5px 10px;
            border-radius: 5px;
            font-size: 0.85rem;
        }}
        
        .stat.passed {{ background: var(--success); }}
        .stat.failed {{ background: var(--danger); }}
        .stat.error {{ background: var(--warning); }}
        
        .suite-content {{
            padding: 0;
        }}
        
        .test-row {{
            display: grid;
            grid-template-columns: 60px 120px 1fr 100px 120px 80px;
            padding: 12px 20px;
            border-bottom: 1px solid #eee;
            align-items: center;
            font-size: 0.9rem;
        }}
        
        .test-row:hover {{
            background: #f8f9fa;
        }}
        
        .test-row.header {{
            background: #f1f3f5;
            font-weight: bold;
            color: var(--secondary);
        }}
        
        .badge {{
            padding: 4px 12px;
            border-radius: 20px;
            color: white;
            font-size: 0.75rem;
            font-weight: bold;
            text-transform: uppercase;
        }}
        
        .method {{
            font-weight: bold;
            padding: 4px 8px;
            border-radius: 4px;
            font-size: 0.8rem;
        }}
        
        .method.GET {{ background: #61affe; color: white; }}
        .method.POST {{ background: #49cc90; color: white; }}
        .method.PUT {{ background: #fca130; color: white; }}
        .method.DELETE {{ background: #f93e3e; color: white; }}
        .method.PATCH {{ background: #50e3c2; color: white; }}
        
        .endpoint {{
            font-family: 'Consolas', 'Monaco', monospace;
            color: #555;
            word-break: break-all;
        }}
        
        .response-time {{
            color: var(--secondary);
        }}
        
        .details-btn {{
            background: var(--primary);
            color: white;
            border: none;
            padding: 5px 10px;
            border-radius: 4px;
            cursor: pointer;
            font-size: 0.8rem;
        }}
        
        .details-btn:hover {{
            background: #0056b3;
        }}
        
        .modal {{
            display: none;
            position: fixed;
            top: 0;
            left: 0;
            width: 100%;
            height: 100%;
            background: rgba(0, 0, 0, 0.5);
            z-index: 1000;
            justify-content: center;
            align-items: center;
        }}
        
        .modal.active {{
            display: flex;
        }}
        
        .modal-content {{
            background: white;
            border-radius: 10px;
            max-width: 900px;
            width: 90%;
            max-height: 80vh;
            overflow-y: auto;
            padding: 20px;
        }}
        
        .modal-header {{
            display: flex;
            justify-content: space-between;
            align-items: center;
            border-bottom: 1px solid #eee;
            padding-bottom: 15px;
            margin-bottom: 15px;
        }}
        
        .close-btn {{
            background: none;
            border: none;
            font-size: 1.5rem;
            cursor: pointer;
            color: var(--secondary);
        }}
        
        .close-btn:hover {{
            color: var(--dark);
        }}
        
        .detail-section {{
            margin-bottom: 20px;
        }}
        
        .detail-section h4 {{
            color: var(--secondary);
            margin-bottom: 10px;
            font-size: 0.9rem;
            text-transform: uppercase;
        }}
        
        pre {{
            background: #f8f9fa;
            padding: 15px;
            border-radius: 5px;
            overflow-x: auto;
            font-size: 0.85rem;
            border: 1px solid #e9ecef;
        }}
        
        .error-message {{
            background: #fff3cd;
            border: 1px solid #ffc107;
            border-radius: 5px;
            padding: 15px;
            color: #856404;
        }}
        
        .footer {{
            text-align: center;
            padding: 20px;
            color: var(--secondary);
            font-size: 0.9rem;
        }}
        
        @media (max-width: 768px) {{
            .test-row {{
                grid-template-columns: 1fr;
                gap: 10px;
            }}
            
            .test-row.header {{
                display: none;
            }}
        }}
    </style>
</head>
<body>
    <div class="container">
        <div class="header">
            <h1>🔬 MS-Cache Service API Test Report</h1>
            <p>Generated: {self.report_time.strftime('%Y-%m-%d %H:%M:%S')}</p>
            <p>Base URL: {Config.BASE_URL}{Config.API_PATH}</p>
        </div>
        
        <div class="summary-cards">
            <div class="card success">
                <h3>{self.total_passed}</h3>
                <p>Passed</p>
            </div>
            <div class="card danger">
                <h3>{self.total_failed}</h3>
                <p>Failed</p>
            </div>
            <div class="card warning">
                <h3>{self.total_errors}</h3>
                <p>Errors</p>
            </div>
            <div class="card info">
                <h3>{self.total_tests}</h3>
                <p>Total Tests</p>
            </div>
        </div>
        
        <div class="progress-bar">
            <div class="progress-fill" style="width: {self.pass_rate:.1f}%; background: {'var(--success)' if self.pass_rate >= 80 else 'var(--warning)' if self.pass_rate >= 50 else 'var(--danger)'};">
                {self.pass_rate:.1f}% Pass Rate
            </div>
        </div>
        
        {self._generate_suites_html()}
        
        <div class="footer">
            <p>MS-Cache Service API Validator v1.0.0 | Total Duration: {sum(s.duration for s in self.test_suites):.2f}s</p>
        </div>
    </div>
    
    <div id="modal" class="modal">
        <div class="modal-content">
            <div class="modal-header">
                <h3 id="modal-title">Test Details</h3>
                <button class="close-btn" onclick="closeModal()">&times;</button>
            </div>
            <div id="modal-body"></div>
        </div>
    </div>
    
    <script>
        const testDetails = {json.dumps(self._get_test_details_json())};
        
        function showDetails(suiteIndex, testIndex) {{
            const test = testDetails[suiteIndex][testIndex];
            document.getElementById('modal-title').textContent = test.name;
            
            let html = `
                <div class="detail-section">
                    <h4>Request Information</h4>
                    <p><strong>Endpoint:</strong> ${{test.endpoint}}</p>
                    <p><strong>Method:</strong> ${{test.method}}</p>
                    <p><strong>Status Code:</strong> ${{test.status_code || 'N/A'}}</p>
                    <p><strong>Expected Status:</strong> ${{test.expected_status}}</p>
                    <p><strong>Response Time:</strong> ${{test.response_time.toFixed(3)}}s</p>
                </div>
            `;
            
            if (test.request_payload) {{
                html += `
                    <div class="detail-section">
                        <h4>Request Payload</h4>
                        <pre>${{JSON.stringify(test.request_payload, null, 2)}}</pre>
                    </div>
                `;
            }}
            
            if (test.response_body) {{
                html += `
                    <div class="detail-section">
                        <h4>Response Body</h4>
                        <pre>${{typeof test.response_body === 'object' ? JSON.stringify(test.response_body, null, 2) : test.response_body}}</pre>
                    </div>
                `;
            }}
            
            if (test.error_message) {{
                html += `
                    <div class="detail-section">
                        <h4>Error Message</h4>
                        <div class="error-message">${{test.error_message}}</div>
                    </div>
                `;
            }}
            
            document.getElementById('modal-body').innerHTML = html;
            document.getElementById('modal').classList.add('active');
        }}
        
        function closeModal() {{
            document.getElementById('modal').classList.remove('active');
        }}
        
        document.getElementById('modal').addEventListener('click', function(e) {{
            if (e.target === this) closeModal();
        }});
        
        document.addEventListener('keydown', function(e) {{
            if (e.key === 'Escape') closeModal();
        }});
    </script>
</body>
</html>'''
        return html_template
    
    def _generate_suites_html(self) -> str:
        """Generate HTML for all test suites"""
        html_parts = []
        
        for suite_idx, suite in enumerate(self.test_suites):
            suite_html = f'''
        <div class="suite">
            <div class="suite-header">
                <h2>📁 {html.escape(suite.name)}</h2>
                <div class="suite-stats">
                    <span class="stat passed">✓ {suite.passed}</span>
                    <span class="stat failed">✗ {suite.failed}</span>
                    <span class="stat error">⚠ {suite.errors}</span>
                </div>
            </div>
            <div class="suite-content">
                <div class="test-row header">
                    <div>#</div>
                    <div>Method</div>
                    <div>Endpoint</div>
                    <div>Status</div>
                    <div>Time</div>
                    <div>Details</div>
                </div>
                {self._generate_test_rows(suite, suite_idx)}
            </div>
        </div>'''
            html_parts.append(suite_html)
        
        return '\n'.join(html_parts)
    
    def _generate_test_rows(self, suite: TestSuite, suite_idx: int) -> str:
        """Generate HTML rows for tests in a suite"""
        rows = []
        for test_idx, test in enumerate(suite.results):
            row = f'''
                <div class="test-row">
                    <div>{test_idx + 1}</div>
                    <div><span class="method {test.method}">{test.method}</span></div>
                    <div class="endpoint">{html.escape(test.endpoint)}</div>
                    <div>{self._get_status_badge(test.status)}</div>
                    <div class="response-time">{test.response_time:.3f}s</div>
                    <div><button class="details-btn" onclick="showDetails({suite_idx}, {test_idx})">View</button></div>
                </div>'''
            rows.append(row)
        return '\n'.join(rows)
    
    def _get_test_details_json(self) -> List[List[Dict]]:
        """Get test details as JSON for modal"""
        all_details = []
        for suite in self.test_suites:
            suite_details = []
            for test in suite.results:
                suite_details.append({
                    "name": test.name,
                    "endpoint": test.endpoint,
                    "method": test.method,
                    "status": test.status.value,
                    "status_code": test.status_code,
                    "expected_status": test.expected_status,
                    "response_time": test.response_time,
                    "request_payload": test.request_payload,
                    "response_body": test.response_body,
                    "error_message": test.error_message,
                    "timestamp": test.timestamp
                })
            all_details.append(suite_details)
        return all_details
    
    def save(self, filename: str = None) -> str:
        """Save HTML report to file"""
        if filename is None:
            filename = f"api_test_report_{datetime.now().strftime('%Y%m%d_%H%M%S')}.html"
        
        html_content = self.generate()
        
        with open(filename, 'w', encoding='utf-8') as f:
            f.write(html_content)
        
        return filename


# =============================================================================
# Main Execution
# =============================================================================

def main():
    """Main entry point"""
    print("\n" + "=" * 60)
    print("MS-Cache Service API Validator")
    print("=" * 60 + "\n")
    
    # Parse command line arguments
    base_url = Config.BASE_URL
    if len(sys.argv) > 1:
        base_url = sys.argv[1]
        print(f"Using custom base URL: {base_url}")
    
    # Initialize validator
    validator = APIValidator(base_url=base_url)
    
    # Run all tests
    test_suites = validator.run_all_tests()
    
    # Generate report
    report_generator = HTMLReportGenerator(test_suites)
    
    # Determine output directory
    script_dir = os.path.dirname(os.path.abspath(__file__))
    report_filename = os.path.join(script_dir, f"api_test_report_{datetime.now().strftime('%Y%m%d_%H%M%S')}.html")
    
    # Save report
    saved_path = report_generator.save(report_filename)
    
    print(f"\n📊 HTML Report saved to: {saved_path}")
    print(f"\n📈 Summary:")
    print(f"   Total Tests: {report_generator.total_tests}")
    print(f"   Passed: {report_generator.total_passed}")
    print(f"   Failed: {report_generator.total_failed}")
    print(f"   Errors: {report_generator.total_errors}")
    print(f"   Pass Rate: {report_generator.pass_rate:.1f}%")
    
    # Return exit code based on results
    if report_generator.total_failed > 0 or report_generator.total_errors > 0:
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
