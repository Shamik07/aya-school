import 'dart:convert';

import 'package:flutter_aya/core/api/api_exception.dart';
import 'package:flutter_aya/core/api/aya_api_client.dart';
import 'package:flutter_aya/core/auth/mock_auth_api.dart';
import 'package:flutter_aya/core/auth/session.dart';
import 'package:flutter_aya/core/dms/mock_dms_api.dart';
import 'package:flutter_aya/core/finance/finance_payroll_models.dart';
import 'package:flutter_aya/core/finance/http_finance_payroll_api.dart';
import 'package:flutter_aya/core/finance/mock_finance_payroll_api.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';

void main() {
  group('HttpFinancePayrollApi (S3.1, S3.2, S3.3)', () {
    test(
      'verifies all Stage 3 Fees/UPI/UTR, Monthly CashFlow, 4-Tab Payroll, and SaaS CRM HTTP contracts',
      () async {
        Map<String, dynamic>? capturedSettingsPatch;
        Map<String, dynamic>? capturedCreateFee;
        Map<String, dynamic>? capturedSubmitUtr;
        Map<String, dynamic>? capturedReconcile;
        Map<String, dynamic>? capturedCollect;
        Map<String, dynamic>? capturedCashflowPost;
        Map<String, dynamic>? capturedSalaryPkgPost;
        Map<String, dynamic>? capturedSaasPay;
        Map<String, dynamic>? capturedAdminPlanPost;
        Map<String, dynamic>? capturedClientNotePost;

        final client = AyaApiClient(
          baseUrl: 'http://127.0.0.1:8080',
          httpClient: MockClient((request) async {
            final routeKey = '${request.method} ${request.url.path}';
            switch (routeKey) {
              // S3.1 Fees & UPI
              case 'GET /api/v1/fees/settings':
                return http.Response(
                  jsonEncode({
                    'school_id': 1,
                    'settings': {
                      'receiver_upi_id': 'ayacampus@sbi',
                      'merchant_name': 'Aya Demo Academy Trust',
                      'gstin': '27AABCA1001M1Z2',
                      'default_tax_rate': 0.0,
                      'default_tax_title': 'Education Exempt',
                      'late_fee_grace_days': 7,
                      'late_fee_flat_amount': 250.0,
                    },
                  }),
                  200,
                );

              case 'PATCH /api/v1/fees/settings':
                capturedSettingsPatch =
                    jsonDecode(request.body) as Map<String, dynamic>;
                return http.Response(
                  jsonEncode({
                    'school_id': 1,
                    'settings': {
                      'receiver_upi_id':
                          capturedSettingsPatch!['receiver_upi_id'],
                      'merchant_name': capturedSettingsPatch!['merchant_name'],
                      'gstin': capturedSettingsPatch!['gstin'],
                      'default_tax_rate':
                          capturedSettingsPatch!['default_tax_rate'] ?? 0.0,
                      'default_tax_title': 'GST',
                      'late_fee_grace_days': 10,
                      'late_fee_flat_amount': 300.0,
                    },
                  }),
                  200,
                );

              case 'GET /api/v1/fees/plans':
                return http.Response(
                  jsonEncode({
                    'school_id': 1,
                    'fee_plans': [
                      {
                        'fee_plan_id': 11,
                        'school_id': 1,
                        'plan_title': 'Annual Composite Plan',
                        'has_installments': true,
                        'number_of_installments': 4,
                        'total_pre_tax_cost': 48000,
                        'tax_rate': 0,
                        'total_post_tax': 48000,
                      },
                    ],
                  }),
                  200,
                );

              case 'POST /api/v1/fees/plans':
                final body = jsonDecode(request.body) as Map<String, dynamic>;
                return http.Response(
                  jsonEncode({
                    'fee_plan': {
                      'fee_plan_id': 12,
                      'school_id': 1,
                      'plan_title': body['plan_title'],
                      'has_installments': body['has_installments'],
                      'number_of_installments':
                          body['number_of_installments'] ?? 2,
                      'total_pre_tax_cost': body['total_pre_tax_cost'],
                      'tax_rate': body['tax_rate'],
                      'total_post_tax': 11800,
                    },
                  }),
                  201,
                );

              case 'PATCH /api/v1/fees/plans/12':
                final body = jsonDecode(request.body) as Map<String, dynamic>;
                return http.Response(
                  jsonEncode({
                    'fee_plan': {
                      'fee_plan_id': 12,
                      'school_id': 1,
                      'plan_title': body['plan_title'] ?? 'Updated Plan',
                      'total_pre_tax_cost': 12000,
                      'total_post_tax': 12000,
                    },
                  }),
                  200,
                );

              case 'DELETE /api/v1/fees/plans/12':
                return http.Response(
                  jsonEncode({'deleted': true, 'fee_plan_id': 12}),
                  200,
                );

              case 'GET /api/v1/fees':
                return http.Response(
                  jsonEncode({
                    'school_id': 1,
                    'fees': [
                      {
                        'fee_id': 21,
                        'school_id': 1,
                        'fee_type': 'class',
                        'title': 'Term 2 Tuition',
                        'line_items': [
                          {'title': 'Tuition', 'amount': 12500},
                        ],
                        'total_pre_tax': 12500,
                        'total_post_tax': 12500,
                      },
                    ],
                  }),
                  200,
                );

              case 'POST /api/v1/fees':
                capturedCreateFee =
                    jsonDecode(request.body) as Map<String, dynamic>;
                return http.Response(
                  jsonEncode({
                    'fee': {
                      'fee_id': 22,
                      'school_id': 1,
                      'fee_type': capturedCreateFee!['fee_type'],
                      'title': capturedCreateFee!['title'],
                      'line_items': capturedCreateFee!['line_items'],
                      'total_pre_tax': 6000,
                      'total_post_tax': 6000,
                    },
                    'assigned_student_count': 2,
                  }),
                  201,
                );

              case 'PATCH /api/v1/fees/22':
                final body = jsonDecode(request.body) as Map<String, dynamic>;
                return http.Response(
                  jsonEncode({
                    'fee': {
                      'fee_id': 22,
                      'school_id': 1,
                      'title': body['title'] ?? 'Updated Fee',
                      'total_pre_tax': 6500,
                      'total_post_tax': 6500,
                    },
                  }),
                  200,
                );

              case 'DELETE /api/v1/fees/22':
                return http.Response(
                  jsonEncode({'deleted': true, 'fee_id': 22}),
                  200,
                );

              case 'GET /api/v1/fees/students':
                expect(
                  request.url.queryParameters['status'],
                  'pending_verification',
                );
                return http.Response(
                  jsonEncode({
                    'school_id': 1,
                    'fee_students': [
                      {
                        'fee_student_id': 301,
                        'fee_id': 21,
                        'school_id': 1,
                        'student_id': 1001,
                        'student_name': 'Asha Patel',
                        'fee_title': 'Term 2 Tuition',
                        'base_amount': 12500,
                        'total_due': 12500,
                        'total_payable': 12500,
                        'payment_status': 'pending_verification',
                        'utr_number': '412345678901',
                      },
                    ],
                  }),
                  200,
                );

              case 'POST /api/v1/fees/students/301/upi-intent':
                return http.Response(
                  jsonEncode({
                    'fee_student_id': 301,
                    'fee_id': 21,
                    'student_id': 1001,
                    'student_name': 'Asha Patel',
                    'fee_title': 'Term 2 Tuition',
                    'receiver_upi_id': 'ayacampus@sbi',
                    'merchant_name': 'Aya Demo Academy Trust',
                    'gstin': '27AABCA1001M1Z2',
                    'base_amount': 12500,
                    'tax_rate': 0,
                    'tax_amount': 0,
                    'late_fee_applied': false,
                    'late_fee_amount': 0,
                    'total_payable': 12500,
                    'txn_ref': 'AYA-FEE-1-301-ABC',
                    'transaction_note': 'Term 2 Tuition - Asha Patel',
                    'upi_uri':
                        'upi://pay?pa=ayacampus@sbi&pn=Aya%20Demo&am=12500.00&cu=INR',
                  }),
                  200,
                );

              case 'POST /api/v1/fees/students/301/submit-utr':
                capturedSubmitUtr =
                    jsonDecode(request.body) as Map<String, dynamic>;
                return http.Response(
                  jsonEncode({
                    'idempotent_replay': false,
                    'fee_student': {
                      'fee_student_id': 301,
                      'fee_id': 21,
                      'school_id': 1,
                      'student_id': 1001,
                      'student_name': 'Asha Patel',
                      'fee_title': 'Term 2 Tuition',
                      'base_amount': 12500,
                      'total_due': 12500,
                      'total_payable': 12500,
                      'payment_status': 'pending_verification',
                      'utr_number': capturedSubmitUtr!['utr_number'],
                    },
                  }),
                  200,
                );

              case 'POST /api/v1/fees/collect':
                capturedCollect =
                    jsonDecode(request.body) as Map<String, dynamic>;
                return http.Response(
                  jsonEncode({
                    'idempotent_replay': false,
                    'receipt_document_id': 88,
                    'cash_flow_id': 41,
                    'fee_student': {
                      'fee_student_id': capturedCollect!['fee_student_id'],
                      'fee_id': 21,
                      'school_id': 1,
                      'student_id': 1001,
                      'student_name': 'Asha Patel',
                      'fee_title': 'Term 2 Tuition',
                      'base_amount': 12500,
                      'total_due': 12500,
                      'total_payable': 12500,
                      'amount_paid': capturedCollect!['amount_paid'],
                      'is_paid': true,
                      'payment_status': 'paid',
                      'receipt_document_id': 88,
                    },
                  }),
                  200,
                );

              case 'POST /api/v1/fees/students/301/reconcile':
                capturedReconcile =
                    jsonDecode(request.body) as Map<String, dynamic>;
                return http.Response(
                  jsonEncode({
                    'decision': capturedReconcile!['decision'],
                    'idempotent_replay': false,
                    'receipt_document_id': 89,
                    'cash_flow_id': 42,
                    'fee_student': {
                      'fee_student_id': 301,
                      'fee_id': 21,
                      'school_id': 1,
                      'student_id': 1001,
                      'student_name': 'Asha Patel',
                      'fee_title': 'Term 2 Tuition',
                      'base_amount': 12500,
                      'total_due': 12500,
                      'total_payable': 12500,
                      'amount_paid': 12500,
                      'is_paid': true,
                      'payment_status': 'paid',
                      'receipt_document_id': 89,
                    },
                  }),
                  200,
                );

              // S3.2 CashFlow & Payroll
              case 'GET /api/v1/finances/cashflow':
                expect(request.url.queryParameters['month'], '2026-12');
                return http.Response(
                  jsonEncode({
                    'school_id': 1,
                    'summary': {
                      'total_income': 96000,
                      'total_expense': 18400,
                      'net': 77600,
                    },
                    'months': [
                      {
                        'cash_flow_monthly_id': 1,
                        'month': '2026-12',
                        'income': 96000,
                        'expense': 18400,
                        'net': 77600,
                      },
                    ],
                    'entries': [
                      {
                        'cash_flow_id': 1,
                        'month': '2026-12',
                        'is_income': false,
                        'title': 'Apex Science Lab Equipment',
                        'type': 'vendor_invoice',
                        'vendor_name': 'Apex Science',
                        'amount': 18400,
                        'document_id': 7,
                      },
                    ],
                  }),
                  200,
                );

              case 'POST /api/v1/finances/cashflow':
                capturedCashflowPost =
                    jsonDecode(request.body) as Map<String, dynamic>;
                return http.Response(
                  jsonEncode({
                    'entry': {
                      'cash_flow_id': 19,
                      'month': capturedCashflowPost!['month'],
                      'is_income': capturedCashflowPost!['is_income'],
                      'title': capturedCashflowPost!['title'],
                      'type': capturedCashflowPost!['type'],
                      'vendor_name': capturedCashflowPost!['vendor_name'],
                      'amount': capturedCashflowPost!['amount'],
                    },
                  }),
                  201,
                );

              case 'PATCH /api/v1/finances/cashflow/19':
                final body = jsonDecode(request.body) as Map<String, dynamic>;
                return http.Response(
                  jsonEncode({
                    'entry': {
                      'cash_flow_id': 19,
                      'month': '2026-12',
                      'is_income': false,
                      'title': body['title'] ?? 'Updated Entry',
                      'type': 'vendor_invoice',
                      'amount': body['amount'] ?? 4500,
                    },
                  }),
                  200,
                );

              case 'DELETE /api/v1/finances/cashflow/19':
                return http.Response(
                  jsonEncode({'deleted': true, 'cash_flow_id': 19}),
                  200,
                );

              case 'GET /api/v1/salaries/packages':
                return http.Response(
                  jsonEncode({
                    'school_id': 1,
                    'packages': [
                      {
                        'package_id': 1,
                        'school_id': 1,
                        'title': 'Senior Teacher Band A',
                        'role_band': 'teacher',
                        'base_salary': 42000,
                        'gross_earnings': 61000,
                        'total_deductions': 6000,
                        'net_salary': 55000,
                      },
                    ],
                  }),
                  200,
                );

              case 'POST /api/v1/salaries/packages':
                capturedSalaryPkgPost =
                    jsonDecode(request.body) as Map<String, dynamic>;
                return http.Response(
                  jsonEncode({
                    'package': {
                      'package_id': 5,
                      'school_id': 1,
                      'title': capturedSalaryPkgPost!['title'],
                      'role_band': capturedSalaryPkgPost!['role_band'],
                      'base_salary': capturedSalaryPkgPost!['base_salary'],
                      'earnings': capturedSalaryPkgPost!['earnings'],
                      'deductions': capturedSalaryPkgPost!['deductions'],
                      'gross_earnings': 50000,
                      'total_deductions': 4000,
                      'net_salary': 46000,
                    },
                  }),
                  201,
                );

              case 'PATCH /api/v1/salaries/packages/5':
                return http.Response(
                  jsonEncode({
                    'package': {
                      'package_id': 5,
                      'school_id': 1,
                      'title': 'Updated Package',
                      'base_salary': 40000,
                      'gross_earnings': 52000,
                      'total_deductions': 4000,
                      'net_salary': 48000,
                    },
                  }),
                  200,
                );

              case 'DELETE /api/v1/salaries/packages/5':
                return http.Response(
                  jsonEncode({'deleted': true, 'package_id': 5}),
                  200,
                );

              case 'GET /api/v1/salaries/runs':
                return http.Response(
                  jsonEncode({
                    'school_id': 1,
                    'runs': [
                      {
                        'salary_month_id': 1,
                        'school_id': 1,
                        'month': '2026-12',
                        'employee_count': 3,
                        'total_gross': 198000,
                        'total_deductions': 21000,
                        'total_net': 177000,
                        'paid_count': 1,
                        'pending_count': 2,
                      },
                    ],
                  }),
                  200,
                );

              case 'POST /api/v1/salaries/runs':
                final body = jsonDecode(request.body) as Map<String, dynamic>;
                return http.Response(
                  jsonEncode({
                    'run': {
                      'salary_month_id': 2,
                      'school_id': 1,
                      'month': body['month'],
                      'employee_count': 4,
                      'total_gross': 240000,
                      'total_deductions': 24000,
                      'total_net': 216000,
                      'paid_count': 0,
                      'pending_count': 4,
                    },
                    'generated_count': 4,
                    'existing_count': 0,
                  }),
                  201,
                );

              case 'GET /api/v1/salaries/employees':
                expect(request.url.queryParameters['month'], '2027-01');
                return http.Response(
                  jsonEncode({
                    'school_id': 1,
                    'employee_salaries': [
                      {
                        'employee_salary_id': 810,
                        'salary_month_id': 2,
                        'month': '2027-01',
                        'employee_id': 1,
                        'employee_prime_id': 104,
                        'employee_reg_id': 'EMP-104',
                        'employee_name': 'Kabir Sharma',
                        'base_salary': 42000,
                        'earnings': 61000,
                        'deductions': 6000,
                        'total_salary': 55000,
                        'payment_status': 'pending',
                      },
                    ],
                  }),
                  200,
                );

              case 'POST /api/v1/salaries/employees/810/pay':
                return http.Response(
                  jsonEncode({
                    'idempotent_replay': false,
                    'receipt_document_id': 95,
                    'cash_flow_id': 60,
                    'employee_salary': {
                      'employee_salary_id': 810,
                      'salary_month_id': 2,
                      'month': '2027-01',
                      'employee_id': 1,
                      'employee_prime_id': 104,
                      'employee_reg_id': 'EMP-104',
                      'employee_name': 'Kabir Sharma',
                      'base_salary': 42000,
                      'earnings': 61000,
                      'deductions': 6000,
                      'total_salary': 55000,
                      'salary_released': true,
                      'payment_status': 'paid',
                      'receipt_document_id': 95,
                    },
                  }),
                  200,
                );

              case 'GET /api/v1/salaries/my-payslips':
                return http.Response(
                  jsonEncode({
                    'school_id': 1,
                    'prime_id': 104,
                    'payslips': [
                      {
                        'employee_salary_id': 810,
                        'salary_month_id': 2,
                        'month': '2027-01',
                        'employee_id': 1,
                        'employee_prime_id': 104,
                        'employee_reg_id': 'EMP-104',
                        'employee_name': 'Kabir Sharma',
                        'base_salary': 42000,
                        'earnings': 61000,
                        'deductions': 6000,
                        'total_salary': 55000,
                        'salary_released': true,
                        'payment_status': 'paid',
                        'receipt_document_id': 95,
                      },
                    ],
                  }),
                  200,
                );

              // S3.3 SaaS Subscriptions & Main Admin CRM
              case 'GET /api/v1/subscription':
                return http.Response(
                  jsonEncode({
                    'school_id': 1,
                    'platform_upi_id': 'ayaplatform@icici',
                    'platform_merchant_name': 'Aya Education Platform',
                    'platform_gstin': '27AABCA2026K1Z5',
                    'current_plan': {
                      'subscription_plan_id': 1,
                      'plan_title': 'Aya Pro Campus Annual',
                      'plan_abb': 'PRO365',
                      'number_of_days': 365,
                      'charge_per_student': 180,
                      'tax_title': 'GST',
                      'tax_rate': 18,
                    },
                    'usage_counters': {
                      'active_students': 242,
                      'active_teachers': 18,
                      'active_staff': 9,
                      'dms_documents_count': 164,
                      'sms_quota': 10000,
                    },
                    'subscription': {
                      'subscription_client_id': 1,
                      'is_active': true,
                    },
                    'bills': [
                      {
                        'subscription_bill_id': 601,
                        'billed_subscription_plan_id': 1,
                        'bill_title': 'FY 2027 Renewal',
                        'pre_paid_number_of_students': 250,
                        'total_bill_pre_tax': 45000,
                        'taxed_amount': 8100,
                        'total_bill_post_tax': 53100,
                        'is_paid': false,
                        'payment_status': 'pending',
                      },
                    ],
                  }),
                  200,
                );

              case 'POST /api/v1/subscription/bills/601/upi-intent':
                return http.Response(
                  jsonEncode({
                    'subscription_bill_id': 601,
                    'school_id': 1,
                    'bill_title': 'FY 2027 Renewal',
                    'platform_upi_id': 'ayaplatform@icici',
                    'platform_merchant_name': 'Aya Education Platform',
                    'platform_gstin': '27AABCA2026K1Z5',
                    'base_amount': 45000,
                    'tax_rate': 18,
                    'tax_amount': 8100,
                    'total_payable': 53100,
                    'txn_ref': 'AYA-SAAS-1-601',
                    'upi_uri':
                        'upi://pay?pa=ayaplatform@icici&pn=Aya&am=53100.00&cu=INR',
                  }),
                  200,
                );

              case 'POST /api/v1/subscription/bills/601/pay':
                capturedSaasPay =
                    jsonDecode(request.body) as Map<String, dynamic>;
                return http.Response(
                  jsonEncode({
                    'idempotent_replay': false,
                    'receipt_document_id': 102,
                    'bill': {
                      'subscription_bill_id': 601,
                      'billed_subscription_plan_id': 1,
                      'bill_title': 'FY 2027 Renewal',
                      'pre_paid_number_of_students': 250,
                      'total_bill_pre_tax': 45000,
                      'taxed_amount': 8100,
                      'total_bill_post_tax': 53100,
                      'is_paid': true,
                      'payment_status': 'paid',
                      'utr_number': capturedSaasPay!['utr_number'],
                      'receipt_document_id': 102,
                    },
                  }),
                  200,
                );

              case 'GET /api/v1/admin/subscription-plans':
                return http.Response(
                  jsonEncode({
                    'plans': [
                      {
                        'subscription_plan_id': 1,
                        'plan_title': 'Aya Pro Campus Annual',
                        'plan_abb': 'PRO365',
                        'charge_per_student': 180,
                      },
                    ],
                    'clients': [
                      {
                        'subscription_client_id': 1,
                        'school_id': 1,
                        'school_title': 'Aya Demo Academy',
                        'is_active': true,
                        'current_subscription_plan_id': 1,
                        'plan_title': 'Aya Pro Campus Annual',
                      },
                    ],
                  }),
                  200,
                );

              case 'POST /api/v1/admin/subscription-plans':
                capturedAdminPlanPost =
                    jsonDecode(request.body) as Map<String, dynamic>;
                return http.Response(
                  jsonEncode({
                    'plan': {
                      'subscription_plan_id': 9,
                      'plan_title': capturedAdminPlanPost!['plan_title'],
                      'plan_abb': 'ENT',
                      'charge_per_student':
                          capturedAdminPlanPost!['charge_per_student'],
                    },
                  }),
                  201,
                );

              case 'PATCH /api/v1/admin/subscription-plans/9':
                return http.Response(
                  jsonEncode({
                    'plan': {
                      'subscription_plan_id': 9,
                      'plan_title': 'Aya Enterprise Plus',
                      'plan_abb': 'ENT',
                      'charge_per_student': 240,
                    },
                  }),
                  200,
                );

              case 'GET /api/v1/admin/client-notes':
                return http.Response(
                  jsonEncode({
                    'client_notes': [
                      {
                        'client_note_id': 1,
                        'guest_school_id': 1,
                        'school_id': 1,
                        'school_title': 'Aya Demo Academy',
                        'title': 'Renewal Follow-up',
                        'follow_up_status': 'open',
                      },
                    ],
                  }),
                  200,
                );

              case 'POST /api/v1/admin/client-notes':
                capturedClientNotePost =
                    jsonDecode(request.body) as Map<String, dynamic>;
                return http.Response(
                  jsonEncode({
                    'client_note': {
                      'client_note_id': 7,
                      'guest_school_id': 2,
                      'school_id': 2,
                      'school_title': 'Riverbend Test School',
                      'title': capturedClientNotePost!['title'],
                      'is_reminder': capturedClientNotePost!['is_reminder'],
                      'follow_up_status': 'open',
                    },
                  }),
                  201,
                );

              case 'PATCH /api/v1/admin/client-notes/7':
                final body = jsonDecode(request.body) as Map<String, dynamic>;
                return http.Response(
                  jsonEncode({
                    'client_note': {
                      'client_note_id': 7,
                      'guest_school_id': 2,
                      'school_id': 2,
                      'title': 'Riverbend Call',
                      'follow_up_status':
                          body['follow_up_status'] ?? 'completed',
                    },
                  }),
                  200,
                );

              case 'DELETE /api/v1/admin/client-notes/7':
                return http.Response(
                  jsonEncode({'deleted': true, 'client_note_id': 7}),
                  200,
                );

              default:
                return http.Response('{}', 404);
            }
          }),
        );
        await client.setToken('tok-stage3a');
        final api = HttpFinancePayrollApi(client);

        // S3.1
        final settings = await api.getFeeSettings();
        expect(settings.receiverUpiId, 'ayacampus@sbi');

        final patchedSettings = await api.updateFeeSettings(
          receiverUpiId: 'ayacampus@hdfcbank',
          merchantName: 'Aya Campus Trust',
          gstin: '27AABCA1001M1Z2',
          defaultTaxRate: 18.0,
        );
        expect(patchedSettings.receiverUpiId, 'ayacampus@hdfcbank');

        final plans = await api.listFeePlans();
        expect(plans.single.numberOfInstallments, 4);

        final newPlan = await api.createFeePlan(
          planTitle: 'Lab Plan',
          totalPreTaxCost: 10000,
          taxRate: 18,
          hasInstallments: true,
        );
        expect(newPlan.feePlanId, 12);
        await api.updateFeePlan(12, planTitle: 'Updated Lab Plan');
        await api.deleteFeePlan(12);

        final fees = await api.listFees();
        expect(fees.single.title, 'Term 2 Tuition');

        final createdFee = await api.createFee(
          title: 'Sports Fee',
          feeType: 'class',
          lineItems: const [Stage3FeeLineItem(title: 'Coaching', amount: 6000)],
          assignToStudents: true,
        );
        expect(createdFee.assignedStudentCount, 2);
        await api.updateFee(22, title: 'Annual Sports Fee');
        await api.deleteFee(22);

        final dues = await api.listStudentFees(status: 'pending_verification');
        expect(dues.single.upiStatus.name, 'pendingVerification');

        final intent = await api.createFeeUpiIntent(301);
        expect(intent.upiUri, startsWith('upi://pay?pa=ayacampus@sbi'));

        final utrRes = await api.submitFeeUtr(301, utrNumber: '712345678901');
        expect(utrRes.feeStudent.utrNumber, '712345678901');

        final counterRes = await api.collectCounterFee(
          feeStudentId: 301,
          collectedMethod: 'cash',
          amountPaid: 12500,
        );
        expect(counterRes.receiptDocumentId, 88);

        final recRes = await api.reconcileFeeUtr(301, approve: true);
        expect(recRes.decision, 'approve');
        expect(recRes.receiptDocumentId, 89);

        // S3.2
        final cf = await api.listCashFlow(month: '2026-12');
        expect(cf.summary.net, 77600);

        final createdCf = await api.createCashFlowEntry(
          month: '2026-12',
          isIncome: false,
          title: 'Stationery Invoice',
          type: 'vendor_invoice',
          vendorName: 'Metro Paper',
          amount: 4200,
        );
        expect(createdCf.cashFlowId, 19);
        await api.updateCashFlowEntry(19, amount: 4500);
        await api.deleteCashFlowEntry(19);

        final pkgs = await api.listSalaryPackages();
        expect(pkgs.single.netSalary, 55000);

        final newPkg = await api.createSalaryPackage(
          title: 'Junior Teacher Band',
          baseSalary: 38000,
          earnings: const [
            PayrollComponent(code: 'HRA', label: 'HRA', amount: 12000),
          ],
          deductions: const [
            PayrollComponent(code: 'PF', label: 'PF', amount: 4000),
          ],
        );
        expect(newPkg.packageId, 5);
        await api.updateSalaryPackage(5, title: 'Updated Package');
        await api.deleteSalaryPackage(5);

        final runs = await api.listPayrollRuns();
        expect(runs.single.month, '2026-12');

        final createdRun = await api.createPayrollRun(month: '2027-01');
        expect(createdRun.generatedCount, 4);

        final empSals = await api.listEmployeeSalaries(month: '2027-01');
        expect(empSals.single.employeeName, 'Kabir Sharma');

        final paidSal = await api.payEmployeeSalary(810);
        expect(paidSal.receiptDocumentId, 95);

        final mySlips = await api.listMyPayslips();
        expect(mySlips.single.employeePrimeId, 104);

        // S3.3
        final sub = await api.getSubscriptionBundle();
        expect(sub.platformUpiId, 'ayaplatform@icici');
        expect(sub.usageCounters.activeStudents, 242);

        final saasIntent = await api.createSubscriptionBillUpiIntent(601);
        expect(saasIntent.totalPayable, 53100);

        final saasPaid = await api.paySubscriptionBill(
          601,
          utrNumber: '812345678902',
        );
        expect(saasPaid.bill.isPaid, isTrue);
        expect(saasPaid.receiptDocumentId, 102);

        final adminPlans = await api.listAdminSubscriptionPlans();
        expect(adminPlans.plans, isNotEmpty);

        final newSaasPlan = await api.createAdminSubscriptionPlan(
          planTitle: 'Aya Enterprise',
          chargePerStudent: 220,
        );
        expect(newSaasPlan.plan?.subscriptionPlanId, 9);
        await api.updateAdminSubscriptionPlan(9, chargePerStudent: 240);

        final notes = await api.listAdminClientNotes();
        expect(notes.single.title, 'Renewal Follow-up');

        final createdNote = await api.createAdminClientNote(
          schoolId: 2,
          title: 'Riverbend Call',
          isReminder: true,
        );
        expect(createdNote.clientNoteId, 7);
        final completedNote = await api.updateAdminClientNote(
          7,
          followUpStatus: 'completed',
        );
        expect(completedNote.isCompleted, isTrue);
        await api.deleteAdminClientNote(7);
      },
    );
  });

  group('MockFinancePayrollApi RBAC, 12-Digit UTR & %PDF-1.4 DMS Archival', () {
    test(
      'enforces 12-digit UTR format, 409 duplicate_utr rejection, %PDF-1.4 archival, and My Payslips RBAC',
      () async {
        final auth = MockAuthApi();
        final dms = MockDmsApi(authApi: auth);
        final finance = MockFinancePayrollApi(authApi: auth, dmsApi: dms);

        // Guardian submits invalid & duplicate UTRs
        await auth.signIn(
          identifier: MockAuthApi.guardianIdentifier,
          password: MockAuthApi.demoPassword,
        );

        await expectLater(
          () => finance.submitFeeUtr(301, utrNumber: '12345'),
          throwsA(
            isA<ApiException>().having((e) => e.statusCode, 'status', 422),
          ),
        );

        // 412345678901 is already used on bill #302
        await expectLater(
          () => finance.submitFeeUtr(301, utrNumber: '412345678901'),
          throwsA(
            isA<ApiException>()
                .having((e) => e.statusCode, 'status', 409)
                .having((e) => e.code, 'code', 'duplicate_utr'),
          ),
        );

        // Guardian cannot access My Payslips (403)
        await expectLater(
          finance.listMyPayslips,
          throwsA(
            isA<ApiException>().having((e) => e.statusCode, 'status', 403),
          ),
        );

        // Valid 12-digit UTR transitions bill #301 to pending_verification
        final submitted = await finance.submitFeeUtr(
          301,
          utrNumber: '912345678905',
        );
        expect(submitted.feeStudent.paymentStatus, 'pending_verification');

        // Accounts Staff reconciles UTR -> generates real %PDF-1.4 into DmsApi
        await auth.signIn(
          identifier: MockAuthApi.staffAccountsIdentifier,
          password: MockAuthApi.demoPassword,
        );
        final reconciled = await finance.reconcileFeeUtr(301, approve: true);
        expect(reconciled.feeStudent.isPaid, isTrue);
        expect(reconciled.receiptDocumentId, isNotNull);

        final pdfPreview = await dms.previewDocument(
          reconciled.receiptDocumentId!,
        );
        expect(
          latin1.decode(pdfPreview.bytes, allowInvalid: true),
          startsWith('%PDF-1.4'),
        );

        // Teacher My Payslips strictly returns only primeId 104 records
        await auth.signIn(
          identifier: MockAuthApi.teacherIdentifier,
          password: MockAuthApi.demoPassword,
        );
        expect(auth.currentSession?.activeContext.role, AyaRole.teacher);
        final kabirPayslips = await finance.listMyPayslips();
        expect(kabirPayslips, isNotEmpty);
        expect(kabirPayslips.every((s) => s.employeePrimeId == 104), isTrue);
      },
    );
  });
}
