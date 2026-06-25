#!/usr/bin/env python3
"""Analyze API test failures"""
import json
import os

# Get directory of this script
script_dir = os.path.dirname(os.path.abspath(__file__))
report_file = os.path.join(script_dir, 'api_test_report_20260622_134147.html')

with open(report_file, 'r', encoding='utf-8') as f:
    content = f.read()

# Extract testDetails JSON from the HTML
start = content.find('const testDetails = [') + len('const testDetails = ')
end = content.find('];', start) + 1
json_str = content[start:end]

# Parse each suite
suites = json.loads(json_str)

print("Failed Tests:")
print("-" * 80)
for suite in suites:
    for test in suite:
        if test.get('status') == 'FAILED':
            print(f"Name: {test['name']}")
            print(f"Endpoint: {test['endpoint']}")
            print(f"Got: {test['status_code']}, Expected: {test['expected_status']}")
            print(f"Error: {test.get('error_message', 'N/A')}")
            if test.get('response_body'):
                rb = test['response_body']
                if isinstance(rb, dict):
                    print(f"Response: {rb.get('msg', rb.get('detail', str(rb)[:200]))}")
            print("-" * 80)
