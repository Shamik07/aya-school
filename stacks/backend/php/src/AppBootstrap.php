<?php

declare(strict_types=1);

namespace Aya;

use Aya\Config\AppConfig;
use Aya\Controller\AttendanceController;
use Aya\Controller\AuthController;
use Aya\Controller\CampusErpController;
use Aya\Controller\ClassesController;
use Aya\Controller\ContextController;
use Aya\Controller\DashboardController;
use Aya\Controller\DmsController;
use Aya\Controller\EvaluationController;
use Aya\Controller\FinanceExamController;
use Aya\Controller\HealthController;
use Aya\Controller\LearningController;
use Aya\Controller\MastersController;
use Aya\Controller\NoticeController;
use Aya\Controller\OpsController;
use Aya\Controller\PaymentGatewayController;
use Aya\Controller\ProfileController;
use Aya\Controller\SettingsController;
use Aya\Controller\Stage3Controller;
use Aya\Controller\Stage4Controller;
use Aya\Controller\TimetableController;
use Aya\Database\ConnectionProvider;
use Aya\Middleware\AuthMiddleware;
use Aya\Middleware\AyaErrorHandler;
use Aya\Middleware\CorsMiddleware;
use Aya\Middleware\RequestTelemetryMiddleware;
use Aya\Observability\JsonLogger;
use Aya\Observability\SentryReporter;
use Aya\Security\AuthContextService;
use Aya\Service\AttendanceService;
use Aya\Service\CampusErpService;
use Aya\Service\ClassesService;
use Aya\Service\DashboardService;
use Aya\Service\DmsService;
use Aya\Service\EvaluationService;
use Aya\Service\ExamPaperGradingService;
use Aya\Service\FinanceExamService;
use Aya\Service\InteractiveLearningService;
use Aya\Service\LearningService;
use Aya\Service\MastersService;
use Aya\Service\NoticeService;
use Aya\Service\OpsService;
use Aya\Service\PaymentGatewayService;
use Aya\Service\ProfileService;
use Aya\Service\SettingsService;
use Aya\Service\Stage3FinancePayrollService;
use Aya\Service\Stage3WorkflowsHiringAlumniService;
use Aya\Service\Stage4MessagingSocialService;
use Aya\Service\Stage4MicrositeTransitOpsService;
use Aya\Service\TimetableService;
use Aya\Service\UdiseImportService;
use Aya\Storage\StorageFactory;
use PDO;
use Psr\Container\ContainerInterface;
use Psr\Http\Message\ResponseInterface;
use Psr\Http\Message\ServerRequestInterface;
use Slim\App;
use Slim\Factory\AppFactory;
use Slim\Routing\RouteCollectorProxy;

final class AppBootstrap
{
    /**
     * @return App<ContainerInterface|null>
     */
    public static function create(?AppConfig $config = null, ?PDO $pdo = null): App
    {
        $config ??= AppConfig::fromEnv();
        $dbProvider = new ConnectionProvider($pdo);

        $app = AppFactory::create();
        $responseFactory = $app->getResponseFactory();

        $dmsController = static function () use ($dbProvider, $config): DmsController {
            $db = $dbProvider->pdo();
            $auth = new AuthContextService($db, $config);
            return new DmsController(
                new DmsService(
                    $db,
                    $auth,
                    StorageFactory::create($config),
                    $config
                ),
                $auth,
                $db,
                $config
            );
        };

        // Health (public)
        $healthController = new HealthController($config, $dbProvider);
        $app->get('/api/v1/health', [$healthController, 'check']);

        // Auth & 4-stage Onboarding + OIDC (public)
        $app->post('/api/v1/auth/login', function (ServerRequestInterface $req, ResponseInterface $res) use ($dbProvider, $config): ResponseInterface {
            $controller = new AuthController(new AuthContextService($dbProvider->pdo(), $config));
            return $controller->login($req, $res);
        });
        $app->post('/api/v1/auth/oidc', function (ServerRequestInterface $req, ResponseInterface $res) use ($dbProvider, $config): ResponseInterface {
            $controller = new AuthController(new AuthContextService($dbProvider->pdo(), $config));
            return $controller->oidc($req, $res);
        });
        $app->post('/api/v1/auth/register', function (ServerRequestInterface $req, ResponseInterface $res) use ($dbProvider, $config): ResponseInterface {
            $controller = new AuthController(new AuthContextService($dbProvider->pdo(), $config));
            return $controller->register($req, $res);
        });
        $app->post('/api/v1/auth/otp/verify', function (ServerRequestInterface $req, ResponseInterface $res) use ($dbProvider, $config): ResponseInterface {
            $controller = new AuthController(new AuthContextService($dbProvider->pdo(), $config));
            return $controller->verifyOtp($req, $res);
        });
        $app->post('/api/v1/auth/otp/resend', function (ServerRequestInterface $req, ResponseInterface $res) use ($dbProvider, $config): ResponseInterface {
            $controller = new AuthController(new AuthContextService($dbProvider->pdo(), $config));
            return $controller->resendOtp($req, $res);
        });
        $app->post('/api/v1/auth/register/complete', function (ServerRequestInterface $req, ResponseInterface $res) use ($dbProvider, $config): ResponseInterface {
            $controller = new AuthController(new AuthContextService($dbProvider->pdo(), $config));
            return $controller->completeRegistration($req, $res);
        });
        $app->post('/api/v1/auth/pair/exchange', function (ServerRequestInterface $req, ResponseInterface $res) use ($dbProvider, $config): ResponseInterface {
            $controller = new AuthController(new AuthContextService($dbProvider->pdo(), $config));
            return $controller->exchangePairing($req, $res);
        });

        $profileController = static function () use ($dbProvider, $config): ProfileController {
            $db = $dbProvider->pdo();
            $auth = new AuthContextService($db, $config);
            return new ProfileController(
                new ProfileService($db, $auth, StorageFactory::create($config))
            );
        };
        $app->get('/api/v1/profile/media/{key}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $profileController()->streamMedia($req, $res, $args));

        // Public QR verification for generated DMS certificates/TCs & inline preview (Bearer OR signed presign_token)
        $app->get('/api/v1/dms/verify/{verification_token}', function (ServerRequestInterface $req, ResponseInterface $res, array $args) use ($dmsController): ResponseInterface {
            return $dmsController()->verifyPublicToken($req, $res, $args);
        });
        $app->get('/api/v1/dms/documents/{document_id}/preview', function (ServerRequestInterface $req, ResponseInterface $res, array $args) use ($dmsController): ResponseInterface {
            return $dmsController()->previewDocument($req, $res, $args);
        });
        $app->get('/api/v1/public/schools/{id}/gallery/{galleryId}/image', function (ServerRequestInterface $req, ResponseInterface $res, array $args) use ($dmsController): ResponseInterface {
            return $dmsController()->publicGalleryImage($req, $res, $args);
        });

        // Public HMAC-verified Payment Gateway Webhook (S3.1)
        $stage3Controller = static function () use ($dbProvider, $config): Stage3Controller {
            $db = $dbProvider->pdo();
            $auth = new AuthContextService($db, $config);
            return new Stage3Controller(
                new Stage3FinancePayrollService($db, $auth, StorageFactory::create($config), $config),
                new Stage3WorkflowsHiringAlumniService($db, $auth)
            );
        };
        $app->post('/api/v1/webhooks/payments', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->paymentWebhook($req, $res));

        // BYO Bharatiya Payment Gateways (9 providers), single-use redirect bridge & signed zero-login /p/{token} page
        $paymentGatewayController = static function () use ($dbProvider, $config): PaymentGatewayController {
            $db = $dbProvider->pdo();
            $auth = new AuthContextService($db, $config);
            $finance = new Stage3FinancePayrollService($db, $auth, StorageFactory::create($config), $config);
            return new PaymentGatewayController(new PaymentGatewayService($db, $config, $finance));
        };
        $app->post('/api/v1/webhooks/payments/{provider}/{school_id}/{environment}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $paymentGatewayController()->providerWebhook($req, $res, $args));
        $app->map(['GET', 'POST'], '/api/v1/payments/return/{provider}/{school_id}/{environment}/{order_ref}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $paymentGatewayController()->paymentReturn($req, $res, $args));
        $app->map(['GET', 'HEAD'], '/api/v1/payments/checkout-redirect/{redirect_token}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $paymentGatewayController()->checkoutRedirect($req, $res, $args));
        $app->get('/api/v1/p/{token}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $paymentGatewayController()->publicPaymentPage($req, $res, $args));
        $app->post('/api/v1/p/{token}/checkout', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $paymentGatewayController()->startPublicPaymentCheckout($req, $res, $args));
        $app->get('/p/{token}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $paymentGatewayController()->publicPaymentPage($req, $res, $args));
        $app->post('/p/{token}/checkout', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $paymentGatewayController()->startPublicPaymentCheckout($req, $res, $args));

        $stage4Controller = static function () use ($dbProvider, $config): Stage4Controller {
            $db = $dbProvider->pdo();
            $auth = new AuthContextService($db, $config);
            $social = new Stage4MessagingSocialService($db, $auth);
            return new Stage4Controller(
                $social,
                new Stage4MicrositeTransitOpsService($db, $auth, $social, $config)
            );
        };

        // Public non-PII guest school discovery, $0 Map of Schools, 14-Tab Microsite & Lead Enquiries
        $app->get('/api/v1/guest-schools', function (ServerRequestInterface $req, ResponseInterface $res) use ($dbProvider, $config): ResponseInterface {
            $db = $dbProvider->pdo();
            $controller = new OpsController(new OpsService($db, new AuthContextService($db, $config)));
            return $controller->guestSchools($req, $res);
        });
        $app->get('/api/v1/guest-schools/map', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage4Controller()->publicGuestSchoolsMap($req, $res));
        $app->get('/api/v1/guest-schools/{guest_school_id}/microsite', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->publicMicrosite($req, $res, $args));
        $app->post('/api/v1/guest-schools/{guest_school_id}/enquiries', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->submitPublicMicrositeEnquiry($req, $res, $args));

        $app->get('/api/v1/guest-schools/{guest_school_id}/results', function (ServerRequestInterface $req, ResponseInterface $res, array $args) use ($dbProvider, $config): ResponseInterface {
            $db = $dbProvider->pdo();
            $controller = new FinanceExamController(new FinanceExamService($db, new AuthContextService($db, $config)));
            return $controller->guestSchoolResults($req, $res, $args);
        });

        // Authenticated /api/v1/* routes (deny-by-default for anything outside this group)
        $authMiddleware = new class ($dbProvider, $config) implements \Psr\Http\Server\MiddlewareInterface {
            public function __construct(
                private readonly ConnectionProvider $dbProvider,
                private readonly AppConfig $config
            ) {
            }

            public function process(ServerRequestInterface $request, \Psr\Http\Server\RequestHandlerInterface $handler): ResponseInterface
            {
                $inner = new AuthMiddleware(new AuthContextService($this->dbProvider->pdo(), $this->config));
                return $inner->process($request, $handler);
            }
        };

        $app->group('/api/v1', function (RouteCollectorProxy $group) use ($dbProvider, $config, $dmsController, $profileController, $stage3Controller, $stage4Controller, $paymentGatewayController): void {
            $erpController = static function () use ($dbProvider, $config): CampusErpController {
                $db = $dbProvider->pdo();
                $auth = new AuthContextService($db, $config);
                return new CampusErpController(
                    new CampusErpService($db, $auth),
                    new UdiseImportService($db, $auth)
                );
            };
            $timetableController = static function () use ($dbProvider, $config): TimetableController {
                $db = $dbProvider->pdo();
                return new TimetableController(new TimetableService($db, new AuthContextService($db, $config)));
            };

            $group->post('/auth/logout', function (ServerRequestInterface $req, ResponseInterface $res) use ($dbProvider, $config): ResponseInterface {
                $controller = new AuthController(new AuthContextService($dbProvider->pdo(), $config));
                return $controller->logout($req, $res);
            });

            $group->get('/auth/me', function (ServerRequestInterface $req, ResponseInterface $res) use ($dbProvider, $config): ResponseInterface {
                $controller = new AuthController(new AuthContextService($dbProvider->pdo(), $config));
                return $controller->me($req, $res);
            });

            $group->post('/auth/pair/create', function (ServerRequestInterface $req, ResponseInterface $res) use ($dbProvider, $config): ResponseInterface {
                $controller = new AuthController(new AuthContextService($dbProvider->pdo(), $config));
                return $controller->createPairing($req, $res);
            });

            $group->post('/auth/pair/{pairing_id}/revoke', function (ServerRequestInterface $req, ResponseInterface $res, array $args) use ($dbProvider, $config): ResponseInterface {
                $controller = new AuthController(new AuthContextService($dbProvider->pdo(), $config));
                return $controller->revokePairing($req, $res, $args);
            });

            $group->post('/context/switch', function (ServerRequestInterface $req, ResponseInterface $res) use ($dbProvider, $config): ResponseInterface {
                $controller = new ContextController(new AuthContextService($dbProvider->pdo(), $config));
                return $controller->switchContext($req, $res);
            });

            // Self Profile & School Member Profile (§3.5)
            $group->get('/profile', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $profileController()->getSelf($req, $res));
            $group->patch('/profile', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $profileController()->updateSelf($req, $res));
            $group->post('/profile/media', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $profileController()->uploadMedia($req, $res));
            $group->get('/schools/{school_id}/users/{prime_id}/profile', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $profileController()->getUserProfile($req, $res, $args));

            // Stage 1 Approval Queue
            $group->get('/registrations', function (ServerRequestInterface $req, ResponseInterface $res) use ($dbProvider, $config): ResponseInterface {
                $controller = new AuthController(new AuthContextService($dbProvider->pdo(), $config));
                return $controller->listRegistrations($req, $res);
            });
            $group->post('/registrations/{registration_id}/decide', function (ServerRequestInterface $req, ResponseInterface $res, array $args) use ($dbProvider, $config): ResponseInterface {
                $controller = new AuthController(new AuthContextService($dbProvider->pdo(), $config));
                return $controller->decideRegistration($req, $res, $args);
            });

            // Stage 1 Curriculum 7-Level CRUD (static /tree before /{level})
            $group->get('/curriculum/tree', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $erpController()->curriculumTree($req, $res));
            $group->get('/curriculum/{level}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->listCurriculum($req, $res, $args));
            $group->post('/curriculum/{level}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->createCurriculum($req, $res, $args));
            $group->patch('/curriculum/{level}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->updateCurriculum($req, $res, $args));
            $group->patch('/curriculum/{level}/{item_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->updateCurriculum($req, $res, $args));
            $group->delete('/curriculum/{level}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->deleteCurriculum($req, $res, $args));
            $group->delete('/curriculum/{level}/{item_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->deleteCurriculum($req, $res, $args));

            // Stage 1 School Structure CRUD
            $group->get('/schools/{school_id}/classes', function (ServerRequestInterface $req, ResponseInterface $res, array $args) use ($dbProvider, $config): ResponseInterface {
                $db = $dbProvider->pdo();
                $controller = new ClassesController(new ClassesService($db, new AuthContextService($db, $config)));
                return $controller->listBySchool($req, $res, $args);
            });
            $group->post('/schools/{school_id}/classes', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->createSchoolClass($req, $res, $args));
            $group->patch('/schools/{school_id}/classes', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->updateSchoolClass($req, $res, $args));
            $group->patch('/schools/{school_id}/classes/{class_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->updateSchoolClass($req, $res, $args));
            $group->delete('/schools/{school_id}/classes', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->deleteSchoolClass($req, $res, $args));
            $group->delete('/schools/{school_id}/classes/{class_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->deleteSchoolClass($req, $res, $args));

            $group->post('/schools/{school_id}/divisions', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->createDivision($req, $res, $args));
            $group->patch('/schools/{school_id}/divisions', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->updateDivision($req, $res, $args));
            $group->patch('/schools/{school_id}/divisions/{division_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->updateDivision($req, $res, $args));
            $group->delete('/schools/{school_id}/divisions', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->deleteDivision($req, $res, $args));
            $group->delete('/schools/{school_id}/divisions/{division_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->deleteDivision($req, $res, $args));

            $group->get('/schools/{school_id}/monitors', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->listMonitors($req, $res, $args));
            $group->post('/schools/{school_id}/monitors', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->createMonitor($req, $res, $args));
            $group->patch('/schools/{school_id}/monitors', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->updateMonitor($req, $res, $args));
            $group->patch('/schools/{school_id}/monitors/{monitor_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->updateMonitor($req, $res, $args));
            $group->delete('/schools/{school_id}/monitors', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->deleteMonitor($req, $res, $args));
            $group->delete('/schools/{school_id}/monitors/{monitor_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->deleteMonitor($req, $res, $args));

            $group->post('/schools/{school_id}/classrooms', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->createClassroom($req, $res, $args));
            $group->patch('/schools/{school_id}/classrooms', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->updateClassroom($req, $res, $args));
            $group->patch('/schools/{school_id}/classrooms/{classroom_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->updateClassroom($req, $res, $args));
            $group->delete('/schools/{school_id}/classrooms', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->deleteClassroom($req, $res, $args));
            $group->delete('/schools/{school_id}/classrooms/{classroom_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->deleteClassroom($req, $res, $args));

            $group->get('/schools/{school_id}/allocations', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->listAllocations($req, $res, $args));
            $group->post('/schools/{school_id}/allocations', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->createAllocation($req, $res, $args));
            $group->patch('/schools/{school_id}/allocations', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->updateAllocation($req, $res, $args));
            $group->patch('/schools/{school_id}/allocations/{allocation_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->updateAllocation($req, $res, $args));
            $group->delete('/schools/{school_id}/allocations', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->deleteAllocation($req, $res, $args));
            $group->delete('/schools/{school_id}/allocations/{allocation_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->deleteAllocation($req, $res, $args));

            // Stage 1 Manage Users CRUD & Main Admin Console
            $group->post('/schools/{school_id}/users', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->createSchoolUser($req, $res, $args));
            $group->patch('/schools/{school_id}/users', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->updateSchoolUser($req, $res, $args));
            $group->patch('/schools/{school_id}/users/{prime_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->updateSchoolUser($req, $res, $args));
            $group->post('/schools/{school_id}/guardian-links', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->linkGuardian($req, $res, $args));
            $group->get('/schools/{school_id}/apaar-export', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->exportApaarCsv($req, $res, $args));
            $group->post('/schools/{school_id}/imports/udise', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $erpController()->importUdise($req, $res, $args));
            $group->get('/admin/schools', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $erpController()->adminSchools($req, $res));

            // Attendance
            $group->get('/attendance', function (ServerRequestInterface $req, ResponseInterface $res) use ($dbProvider, $config): ResponseInterface {
                $db = $dbProvider->pdo();
                $controller = new AttendanceController(new AttendanceService($db, new AuthContextService($db, $config)));
                return $controller->index($req, $res);
            });

            $group->post('/attendance', function (ServerRequestInterface $req, ResponseInterface $res) use ($dbProvider, $config): ResponseInterface {
                $db = $dbProvider->pdo();
                $controller = new AttendanceController(new AttendanceService($db, new AuthContextService($db, $config)));
                return $controller->store($req, $res);
            });

            // Notices
            $group->get('/notices', function (ServerRequestInterface $req, ResponseInterface $res) use ($dbProvider, $config): ResponseInterface {
                $db = $dbProvider->pdo();
                $controller = new NoticeController(new NoticeService($db, new AuthContextService($db, $config)));
                return $controller->index($req, $res);
            });

            $group->get('/notices/{notice_id}', function (ServerRequestInterface $req, ResponseInterface $res, array $args) use ($dbProvider, $config): ResponseInterface {
                $db = $dbProvider->pdo();
                $controller = new NoticeController(new NoticeService($db, new AuthContextService($db, $config)));
                return $controller->show($req, $res, $args);
            });

            $group->post('/notices', function (ServerRequestInterface $req, ResponseInterface $res) use ($dbProvider, $config): ResponseInterface {
                $db = $dbProvider->pdo();
                $controller = new NoticeController(new NoticeService($db, new AuthContextService($db, $config)));
                return $controller->store($req, $res);
            });
            $group->post('/notices/{notice_id}/read', function (ServerRequestInterface $req, ResponseInterface $res, array $args) use ($dbProvider, $config): ResponseInterface {
                $db = $dbProvider->pdo();
                $controller = new NoticeController(new NoticeService($db, new AuthContextService($db, $config)));
                return $controller->markRead($req, $res, $args);
            });
            $group->post('/notices/{notice_id}/acknowledge', function (ServerRequestInterface $req, ResponseInterface $res, array $args) use ($dbProvider, $config): ResponseInterface {
                $db = $dbProvider->pdo();
                $controller = new NoticeController(new NoticeService($db, new AuthContextService($db, $config)));
                return $controller->acknowledge($req, $res, $args);
            });
            $group->post('/notices/{notice_id}/remind', function (ServerRequestInterface $req, ResponseInterface $res, array $args) use ($dbProvider, $config): ResponseInterface {
                $db = $dbProvider->pdo();
                $controller = new NoticeController(new NoticeService($db, new AuthContextService($db, $config)));
                return $controller->remind($req, $res, $args);
            });

            // Timetable & Master Templates CRUD (static /templates and /substitutes before /{timetable_daily_id})
            $group->get('/timetable', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $timetableController()->index($req, $res));
            $group->post('/timetable', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $timetableController()->storeDaily($req, $res));
            $group->patch('/timetable', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $timetableController()->updateDaily($req, $res));
            $group->delete('/timetable', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $timetableController()->deleteDaily($req, $res));
            $group->get('/timetable/substitutes', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $timetableController()->substitutes($req, $res));
            $group->post('/timetable/substitutes/assign', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $timetableController()->assignSubstitute($req, $res));
            $group->get('/timetable/templates', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $timetableController()->listTemplates($req, $res));
            $group->post('/timetable/templates', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $timetableController()->storeTemplate($req, $res));
            $group->patch('/timetable/templates', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $timetableController()->updateTemplate($req, $res));
            $group->patch('/timetable/templates/{template_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $timetableController()->updateTemplate($req, $res, $args));
            $group->delete('/timetable/templates', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $timetableController()->deleteTemplate($req, $res));
            $group->delete('/timetable/templates/{template_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $timetableController()->deleteTemplate($req, $res, $args));
            $group->patch('/timetable/{timetable_daily_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $timetableController()->updateDaily($req, $res, $args));
            $group->delete('/timetable/{timetable_daily_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $timetableController()->deleteDaily($req, $res, $args));

            // Unified 8-Pillar DMS 2.0 (/api/v1/dms/*)
            $group->get('/dms/folders', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $dmsController()->listFolders($req, $res));
            $group->post('/dms/folders', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $dmsController()->createFolder($req, $res));
            $group->patch('/dms/folders/{folder_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $dmsController()->updateFolder($req, $res, $args));

            $group->get('/dms/documents', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $dmsController()->listDocuments($req, $res));
            $group->post('/dms/documents', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $dmsController()->createDocument($req, $res));
            $group->post('/dms/documents/batch', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $dmsController()->batchCreateDocuments($req, $res));
            $group->post('/dms/documents/batch-move', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $dmsController()->batchMoveDocuments($req, $res));

            $group->get('/dms/documents/{document_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $dmsController()->showDocument($req, $res, $args));
            $group->patch('/dms/documents/{document_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $dmsController()->updateDocument($req, $res, $args));
            $group->delete('/dms/documents/{document_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $dmsController()->deleteDocument($req, $res, $args));
            $group->post('/dms/documents/{document_id}/versions', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $dmsController()->addVersion($req, $res, $args));
            $group->get('/dms/documents/{document_id}/download', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $dmsController()->downloadDocument($req, $res, $args));
            $group->get('/dms/documents/{document_id}/presign', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $dmsController()->presignDocument($req, $res, $args));
            $group->post('/dms/documents/{document_id}/verify', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $dmsController()->verifyDocument($req, $res, $args));
            $group->post('/dms/documents/{document_id}/links', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $dmsController()->addLink($req, $res, $args));
            $group->delete('/dms/documents/{document_id}/links/{link_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $dmsController()->removeLink($req, $res, $args));

            $group->get('/dms/requirements', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $dmsController()->listRequirements($req, $res));
            $group->post('/dms/requirements', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $dmsController()->createRequirement($req, $res));
            $group->get('/dms/verification-queue', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $dmsController()->verificationQueue($req, $res));

            $group->get('/dms/custody', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $dmsController()->listCustody($req, $res));
            $group->post('/dms/custody', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $dmsController()->createCustody($req, $res));
            $group->patch('/dms/custody/{custody_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $dmsController()->updateCustody($req, $res, $args));

            $group->get('/dms/dispatch', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $dmsController()->listDispatch($req, $res));
            $group->post('/dms/dispatch', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $dmsController()->createDispatch($req, $res));
            $group->patch('/dms/dispatch/{dispatch_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $dmsController()->updateDispatch($req, $res, $args));

            $group->post('/dms/generate', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $dmsController()->generateRecord($req, $res));
            $group->get('/dms/expiring', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $dmsController()->expiringDocuments($req, $res));
            $group->get('/dms/storage/config', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $dmsController()->getStorageConfig($req, $res));
            $group->put('/dms/storage/config', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $dmsController()->updateStorageConfig($req, $res));
            $group->post('/dms/storage/test', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $dmsController()->testStorageConnection($req, $res));
            $group->post('/dms/storage/verify-integrity', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $dmsController()->verifyStorageIntegrity($req, $res));
            $group->post('/dms/org-profile/seed-ngo-starter', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $dmsController()->seedNgoStarterPack($req, $res));

            // Wave B & Stage 2 Parity Routes
            $opsController = static function () use ($dbProvider, $config): OpsController {
                $db = $dbProvider->pdo();
                return new OpsController(new OpsService($db, new AuthContextService($db, $config)));
            };
            $financeExamController = static function () use ($dbProvider, $config): FinanceExamController {
                $db = $dbProvider->pdo();
                $auth = new AuthContextService($db, $config);
                return new FinanceExamController(
                    new FinanceExamService($db, $auth),
                    new ExamPaperGradingService($db, $auth, StorageFactory::create($config))
                );
            };
            $learningController = static function () use ($dbProvider, $config): LearningController {
                $db = $dbProvider->pdo();
                $auth = new AuthContextService($db, $config);
                return new LearningController(
                    new LearningService($db, $auth),
                    new InteractiveLearningService($db, $auth, $config)
                );
            };
            $evaluationController = static function () use ($dbProvider, $config): EvaluationController {
                $db = $dbProvider->pdo();
                return new EvaluationController(new EvaluationService($db, new AuthContextService($db, $config)));
            };
            $settingsController = static function () use ($dbProvider, $config): SettingsController {
                $db = $dbProvider->pdo();
                return new SettingsController(new SettingsService($db, new AuthContextService($db, $config)));
            };

            $group->get('/dashboard', function (ServerRequestInterface $req, ResponseInterface $res) use ($dbProvider, $config): ResponseInterface {
                $db = $dbProvider->pdo();
                $controller = new DashboardController(new DashboardService($db, new AuthContextService($db, $config)));
                return $controller->overview($req, $res);
            });

            // Attendance extended & school directory/structure
            $group->get('/attendance/defaulters', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $opsController()->defaulters($req, $res));
            $group->get('/attendance/employees', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $opsController()->listEmployeeAttendance($req, $res));
            $group->post('/attendance/employees', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $opsController()->storeEmployeeAttendance($req, $res));
            $group->get('/schools/{school_id}/structure', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $opsController()->schoolStructure($req, $res, $args));
            $group->get('/schools/{school_id}/users', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $opsController()->schoolUsers($req, $res, $args));

            // S3.1 6-Tab Fees CRUD, Direct School UPI/QR Intent, 12-Digit UTR Reconciliation & Auto-Archived DMS Receipts
            // (static segments /settings, /plans, /students, /collect registered before /{fee_id})
            $group->get('/fees/settings', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->getFeeSettings($req, $res));
            $group->patch('/fees/settings', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->updateFeeSettings($req, $res));
            $group->put('/fees/settings', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->updateFeeSettings($req, $res));

            // BYO Bharatiya Payment Gateway Config, Orders, Sync, Zero-Login WhatsApp Links & T+1 Settlement Reconciliation
            $group->get('/fees/gateway/providers', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $paymentGatewayController()->listProviders($req, $res));
            $group->get('/fees/gateway/config', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $paymentGatewayController()->getConfig($req, $res));
            $group->put('/fees/gateway/config', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $paymentGatewayController()->updateConfig($req, $res));
            $group->patch('/fees/gateway/config', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $paymentGatewayController()->updateConfig($req, $res));
            $group->post('/fees/gateway/test', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $paymentGatewayController()->testConfig($req, $res));
            $group->get('/fees/gateway/orders', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $paymentGatewayController()->listOrders($req, $res));
            $group->get('/fees/gateway/orders/{order_ref}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $paymentGatewayController()->getOrderStatus($req, $res, $args));
            $group->post('/fees/gateway/orders/{order_ref}/sync', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $paymentGatewayController()->syncOrderStatus($req, $res, $args));
            $group->post('/fees/gateway/settlements/reconcile', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $paymentGatewayController()->reconcileSettlements($req, $res));
            $group->get('/fees/gateway/settlements/export-tally', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $paymentGatewayController()->exportSettlementsTallyCsv($req, $res));
            $group->post('/fees/students/{fee_student_id}/gateway-checkout', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $paymentGatewayController()->createFeeCheckout($req, $res, $args));
            $group->post('/fees/students/{fee_student_id}/payment-link', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $paymentGatewayController()->createPublicPaymentLink($req, $res, $args));

            $group->get('/fees/plans', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->listFeePlans($req, $res));
            $group->post('/fees/plans', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->createFeePlan($req, $res));
            $group->patch('/fees/plans', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->updateFeePlan($req, $res));
            $group->delete('/fees/plans', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->deleteFeePlan($req, $res));
            $group->patch('/fees/plans/{plan_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage3Controller()->updateFeePlan($req, $res, $args));
            $group->delete('/fees/plans/{plan_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage3Controller()->deleteFeePlan($req, $res, $args));

            $group->get('/fees/students', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->listStudentFees($req, $res));
            $group->post('/fees/students/{fee_student_id}/upi-intent', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage3Controller()->createFeeUpiIntent($req, $res, $args));
            $group->post('/fees/students/{fee_student_id}/submit-utr', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage3Controller()->submitFeeUtr($req, $res, $args));
            $group->post('/fees/students/{fee_student_id}/reconcile', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage3Controller()->reconcileFeeUtr($req, $res, $args));
            $group->post('/fees/bank-statement/reconcile', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->reconcileBankStatementCsv($req, $res));
            $group->post('/fees/collect', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->collectFee($req, $res));

            $group->get('/fees', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->listFees($req, $res));
            $group->post('/fees', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->createFee($req, $res));
            $group->patch('/fees', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->updateFee($req, $res));
            $group->delete('/fees', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->deleteFee($req, $res));
            $group->patch('/fees/{fee_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage3Controller()->updateFee($req, $res, $args));
            $group->delete('/fees/{fee_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage3Controller()->deleteFee($req, $res, $args));

            // S3.2 Monthly CashFlow CRUD & 4-Tab Staff Payroll CRUD
            $group->get('/finances/cashflow', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->listCashflow($req, $res));
            $group->post('/finances/cashflow', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->createCashflow($req, $res));
            $group->patch('/finances/cashflow', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->updateCashflow($req, $res));
            $group->delete('/finances/cashflow', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->deleteCashflow($req, $res));
            $group->patch('/finances/cashflow/{cash_flow_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage3Controller()->updateCashflow($req, $res, $args));
            $group->delete('/finances/cashflow/{cash_flow_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage3Controller()->deleteCashflow($req, $res, $args));

            $group->get('/salaries', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $financeExamController()->salaries($req, $res));
            $group->get('/salaries/packages', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->listSalaryPackages($req, $res));
            $group->post('/salaries/packages', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->createSalaryPackage($req, $res));
            $group->patch('/salaries/packages', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->updateSalaryPackage($req, $res));
            $group->delete('/salaries/packages', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->deleteSalaryPackage($req, $res));
            $group->patch('/salaries/packages/{package_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage3Controller()->updateSalaryPackage($req, $res, $args));
            $group->delete('/salaries/packages/{package_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage3Controller()->deleteSalaryPackage($req, $res, $args));
            $group->get('/salaries/runs', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->listPayrollRuns($req, $res));
            $group->post('/salaries/runs', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->createPayrollRun($req, $res));
            $group->get('/salaries/employees', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->listEmployeeSalaries($req, $res));
            $group->post('/salaries/employees/{employee_salary_id}/pay', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage3Controller()->payEmployeeSalary($req, $res, $args));
            $group->get('/salaries/my-payslips', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->listMyPayslips($req, $res));

            // S2.7 3-Tier Exam Center, Question Bank, Question/Solution Paper PDF Generator & S2.8 Answer-Sheet Red-Pen Grader
            $group->get('/exams', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $financeExamController()->listExams($req, $res));
            $group->post('/exams', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $financeExamController()->createExam($req, $res));
            $group->patch('/exams', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $financeExamController()->updateExam($req, $res));
            $group->delete('/exams', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $financeExamController()->deleteExam($req, $res));
            $group->patch('/exams/{exam_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $financeExamController()->updateExam($req, $res, $args));
            $group->delete('/exams/{exam_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $financeExamController()->deleteExam($req, $res, $args));
            $group->get('/exams/{exam_id}/results', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $financeExamController()->examResults($req, $res, $args));
            $group->get('/exams/{exam_id}/submissions', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $financeExamController()->listExamSubmissions($req, $res, $args));
            $group->post('/exams/{exam_id}/submissions', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $financeExamController()->createExamSubmission($req, $res, $args));
            $group->post('/exams/{exam_id}/submissions/{submission_id}/grade', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $financeExamController()->gradeExamSubmission($req, $res, $args));

            $group->get('/question-bank', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $financeExamController()->listQuestionBank($req, $res));
            $group->post('/question-bank', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $financeExamController()->createQuestionBank($req, $res));
            $group->patch('/question-bank', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $financeExamController()->updateQuestionBank($req, $res));
            $group->delete('/question-bank', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $financeExamController()->deleteQuestionBank($req, $res));
            $group->patch('/question-bank/{question_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $financeExamController()->updateQuestionBank($req, $res, $args));
            $group->delete('/question-bank/{question_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $financeExamController()->deleteQuestionBank($req, $res, $args));

            $group->get('/question-papers', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $financeExamController()->listQuestionPapers($req, $res));
            $group->post('/question-papers', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $financeExamController()->createQuestionPaper($req, $res));
            $group->get('/question-papers/{paper_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $financeExamController()->getQuestionPaper($req, $res, $args));
            $group->post('/question-papers/{paper_id}/export-pdf', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $financeExamController()->exportQuestionPaperPdf($req, $res, $args));

            $group->get('/exam-coach/goals', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $financeExamController()->listExamCoachGoals($req, $res));
            $group->post('/exam-coach/goals', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $financeExamController()->storeExamCoachGoal($req, $res));
            $group->patch('/exam-coach/goals/{goal_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $financeExamController()->updateExamCoachGoal($req, $res, $args));
            $group->delete('/exam-coach/goals/{goal_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $financeExamController()->deleteExamCoachGoal($req, $res, $args));

            // S2.9 Smile-Rating Feedback, Doubts & Assignment Per-Student Grading
            $group->get('/feedback', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $learningController()->listFeedback($req, $res));
            $group->post('/feedback', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $learningController()->submitFeedback($req, $res));
            $group->get('/feedback/{id}/doubts', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $learningController()->listFeedbackDoubts($req, $res, $args));
            $group->post('/feedback/{id}/doubts', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $learningController()->createFeedbackDoubt($req, $res, $args));
            $group->patch('/feedback/{id}/doubts/{doubt_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $learningController()->resolveFeedbackDoubt($req, $res, $args));

            $group->get('/assignments', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $learningController()->listAssignments($req, $res));
            $group->post('/assignments', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $learningController()->createAssignment($req, $res));
            $group->post('/assignments/{id}/submit', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $learningController()->submitAssignment($req, $res, $args));
            $group->get('/assignments/{id}/submissions', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $learningController()->listAssignmentSubmissions($req, $res, $args));
            $group->post('/assignments/{id}/submissions/{submission_id}/grade', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $learningController()->gradeAssignmentSubmission($req, $res, $args));

            // S2.6 Live Classrooms (`LiveKit` + External Links), Session Chat & Multi-Page Lesson Planner
            $group->get('/sessions', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $learningController()->listSessions($req, $res));
            $group->post('/sessions', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $learningController()->createSession($req, $res));
            $group->patch('/sessions/{id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $learningController()->updateSession($req, $res, $args));
            $group->post('/sessions/{id}/livekit-token', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $learningController()->mintLivekitToken($req, $res, $args));
            $group->get('/sessions/{id}/messages', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $learningController()->listSessionMessages($req, $res, $args));
            $group->post('/sessions/{id}/messages', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $learningController()->postSessionMessage($req, $res, $args));

            $group->get('/lesson-plans', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $learningController()->listLessonPlans($req, $res));
            $group->post('/lesson-plans', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $learningController()->createLessonPlan($req, $res));
            $group->patch('/lesson-plans', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $learningController()->updateLessonPlan($req, $res));
            $group->delete('/lesson-plans', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $learningController()->deleteLessonPlan($req, $res));
            $group->get('/lesson-plans/{id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $learningController()->getLessonPlan($req, $res, $args));
            $group->patch('/lesson-plans/{id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $learningController()->updateLessonPlan($req, $res, $args));
            $group->delete('/lesson-plans/{id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $learningController()->deleteLessonPlan($req, $res, $args));
            $group->post('/lesson-plans/{id}/pages', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $learningController()->addLessonPlanPage($req, $res, $args));
            $group->patch('/lesson-plans/{id}/pages', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $learningController()->updateLessonPlanPage($req, $res, $args));
            $group->delete('/lesson-plans/{id}/pages', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $learningController()->deleteLessonPlanPage($req, $res, $args));
            $group->patch('/lesson-plans/{id}/pages/{page_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $learningController()->updateLessonPlanPage($req, $res, $args));
            $group->delete('/lesson-plans/{id}/pages/{page_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $learningController()->deleteLessonPlanPage($req, $res, $args));

            // S2.5 4-Tab Digital Library & Content CMS
            $group->get('/library', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $learningController()->listLibrary($req, $res));
            $group->post('/library', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $learningController()->createLibraryItem($req, $res));
            $group->patch('/library', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $learningController()->updateLibraryItem($req, $res));
            $group->delete('/library', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $learningController()->deleteLibraryItem($req, $res));
            $group->patch('/library/{item_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $learningController()->updateLibraryItem($req, $res, $args));
            $group->delete('/library/{item_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $learningController()->deleteLibraryItem($req, $res, $args));

            // S2.1 Interactive Quiz Engine & Leaderboard (static /leaderboard before /{id})
            $group->get('/quizzes', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $learningController()->listQuizzes($req, $res));
            $group->post('/quizzes', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $learningController()->createQuiz($req, $res));
            $group->get('/quizzes/leaderboard', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $learningController()->quizLeaderboard($req, $res));
            $group->get('/quizzes/{id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $learningController()->getQuiz($req, $res, $args));
            $group->patch('/quizzes/{id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $learningController()->updateQuiz($req, $res, $args));
            $group->delete('/quizzes/{id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $learningController()->deleteQuiz($req, $res, $args));
            $group->post('/quizzes/{id}/attempt', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $learningController()->attemptQuiz($req, $res, $args));

            // S2.2 Video Lectures + Timestamped Pop-Quizzes (static /leaderboard before /{id})
            $group->get('/video-lectures', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $learningController()->listVideoLectures($req, $res));
            $group->post('/video-lectures', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $learningController()->createVideoLecture($req, $res));
            $group->patch('/video-lectures', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $learningController()->updateVideoLecture($req, $res));
            $group->delete('/video-lectures', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $learningController()->deleteVideoLecture($req, $res));
            $group->get('/video-lectures/leaderboard', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $learningController()->videoLectureLeaderboard($req, $res));
            $group->get('/video-lectures/{id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $learningController()->getVideoLecture($req, $res, $args));
            $group->patch('/video-lectures/{id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $learningController()->updateVideoLecture($req, $res, $args));
            $group->delete('/video-lectures/{id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $learningController()->deleteVideoLecture($req, $res, $args));
            $group->post('/video-lectures/{id}/pop-quiz-attempt', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $learningController()->attemptPopQuiz($req, $res, $args));

            // S2.4 Playable Conversation Games (static /leaderboard and /questions before /{game_id})
            $group->get('/conversations', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $learningController()->listConversations($req, $res));
            $group->post('/conversations', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $learningController()->createConversation($req, $res));
            $group->get('/conversations/leaderboard', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $learningController()->conversationLeaderboard($req, $res));
            $group->post('/conversations/questions', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $learningController()->createConversationQuestion($req, $res));
            $group->get('/conversations/{game_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $learningController()->getConversationGame($req, $res, $args));
            $group->post('/conversations/{game_id}/turn', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $learningController()->playConversationTurn($req, $res, $args));

            // S2.3 3D Flip-Card Flashcards & Favorites
            $group->get('/review/flashcards', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $learningController()->listFlashcards($req, $res));
            $group->post('/review/flashcards', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $learningController()->createFlashcard($req, $res));
            $group->delete('/review/flashcards', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $learningController()->deleteFlashcard($req, $res));
            $group->delete('/review/flashcards/{id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $learningController()->deleteFlashcard($req, $res, $args));
            $group->post('/review/flashcards/{id}/favorite', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $learningController()->toggleFlashcardFavorite($req, $res, $args));

            $group->get('/achievements', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $learningController()->listAchievements($req, $res));

            // S2.10 360-Degree 5-Dimension Evaluations & Reporting Hierarchy
            $group->get('/evaluations/hierarchy', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $evaluationController()->hierarchy($req, $res));
            $group->get('/evaluations', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $evaluationController()->listEvaluations($req, $res));
            $group->post('/evaluations', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $evaluationController()->storeEvaluation($req, $res));

            // Campus ops: holidays, requests, leaves, enquiries, medical emergencies, support tickets
            $group->get('/holidays', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $opsController()->listHolidays($req, $res));
            $group->post('/holidays', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $opsController()->storeHoliday($req, $res));
            $group->get('/requests', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $opsController()->listRequests($req, $res));
            $group->post('/requests', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $opsController()->storeRequest($req, $res));
            $group->post('/requests/{id}/decide', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $opsController()->decideRequest($req, $res, $args));
            $group->get('/leaves', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $opsController()->listLeaves($req, $res));
            $group->post('/leaves', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $opsController()->storeLeave($req, $res));
            $group->get('/enquiries', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $opsController()->listEnquiries($req, $res));
            $group->post('/enquiries', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $opsController()->storeEnquiry($req, $res));
            $group->get('/medical-emergencies', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage4Controller()->listMedicalEmergencies($req, $res));
            $group->post('/medical-emergencies', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage4Controller()->upsertMedicalEmergencyProfile($req, $res));
            $group->patch('/medical-emergencies', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage4Controller()->upsertMedicalEmergencyProfile($req, $res));
            $group->get('/medical-emergencies/{profile_type}/{target_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->getMedicalEmergencyProfile($req, $res, $args));
            $group->patch('/medical-emergencies/{profile_type}/{target_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->upsertMedicalEmergencyProfile($req, $res, $args));
            $group->put('/medical-emergencies/{profile_type}/{target_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->upsertMedicalEmergencyProfile($req, $res, $args));
            $group->get('/support-tickets', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $opsController()->listSupportTickets($req, $res));
            $group->post('/support-tickets', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $opsController()->storeSupportTicket($req, $res));

            // Settings & S3.3 SaaS Subscriptions + Client Billing
            $group->get('/settings', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $settingsController()->getSettings($req, $res));
            $group->patch('/settings', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $settingsController()->updateSettings($req, $res));
            $group->get('/subscription', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->getSubscription($req, $res));
            $group->post('/subscription/bills/{bill_id}/upi-intent', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage3Controller()->createSubscriptionBillUpiIntent($req, $res, $args));
            $group->post('/subscription/bills/{bill_id}/pay', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage3Controller()->paySubscriptionBill($req, $res, $args));
            $group->get('/admin/subscription-plans', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->listAdminSubscriptionPlans($req, $res));
            $group->post('/admin/subscription-plans', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->createAdminSubscriptionPlan($req, $res));
            $group->patch('/admin/subscription-plans', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->updateAdminSubscriptionPlan($req, $res));
            $group->patch('/admin/subscription-plans/{plan_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage3Controller()->updateAdminSubscriptionPlan($req, $res, $args));
            $group->get('/admin/client-notes', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->listClientNotes($req, $res));
            $group->post('/admin/client-notes', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->createClientNote($req, $res));
            $group->patch('/admin/client-notes', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->updateClientNote($req, $res));
            $group->delete('/admin/client-notes', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->deleteClientNote($req, $res));
            $group->patch('/admin/client-notes/{note_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage3Controller()->updateClientNote($req, $res, $args));
            $group->delete('/admin/client-notes/{note_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage3Controller()->deleteClientNote($req, $res, $args));

            // S3.4 Back-Office & Academic Staff Workflow Hub (Assign, Plan, Staff Workload)
            $group->get('/workflows/assignments', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->listWorkflowAssignments($req, $res));
            $group->post('/workflows/assignments', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->createWorkflowAssignment($req, $res));
            $group->patch('/workflows/assignments', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->updateWorkflowAssignment($req, $res));
            $group->delete('/workflows/assignments', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->deleteWorkflowAssignment($req, $res));
            $group->patch('/workflows/assignments/{task_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage3Controller()->updateWorkflowAssignment($req, $res, $args));
            $group->delete('/workflows/assignments/{task_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage3Controller()->deleteWorkflowAssignment($req, $res, $args));
            $group->post('/workflows/assignments/{task_id}/steps', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage3Controller()->addWorkflowAssignmentStep($req, $res, $args));
            $group->patch('/workflows/assignments/{task_id}/steps/{step_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage3Controller()->updateWorkflowAssignmentStep($req, $res, $args));

            $group->get('/workflows/plans', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->listWorkflowPlans($req, $res));
            $group->post('/workflows/plans', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->createWorkflowPlan($req, $res));
            $group->patch('/workflows/plans', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->updateWorkflowPlan($req, $res));
            $group->delete('/workflows/plans', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->deleteWorkflowPlan($req, $res));
            $group->patch('/workflows/plans/{plan_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage3Controller()->updateWorkflowPlan($req, $res, $args));
            $group->delete('/workflows/plans/{plan_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage3Controller()->deleteWorkflowPlan($req, $res, $args));
            $group->post('/workflows/plans/{plan_id}/steps', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage3Controller()->addWorkflowPlanStep($req, $res, $args));
            $group->patch('/workflows/plans/{plan_id}/steps/{step_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage3Controller()->updateWorkflowPlanStep($req, $res, $args));

            $group->get('/workflows/staff-workload', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->getStaffWorkload($req, $res));

            // S3.5 6-Tab Teacher Vacancies / Hire Tutor & 5-Tab Candidate Application Portal
            // (static /replies and /reviews registered before /{vacancy_id})
            $group->get('/vacancies/replies', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->listVacancyReplies($req, $res));
            $group->post('/vacancies/replies/{reply_id}/shortlist', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage3Controller()->shortlistVacancyReply($req, $res, $args));
            $group->get('/vacancies/reviews', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->listVacancyReviews($req, $res));
            $group->post('/vacancies/reviews', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->createVacancyReview($req, $res));

            $group->get('/vacancies', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->listVacancies($req, $res));
            $group->post('/vacancies', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->createVacancy($req, $res));
            $group->patch('/vacancies', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->updateVacancy($req, $res));
            $group->delete('/vacancies', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->deleteVacancy($req, $res));
            $group->patch('/vacancies/{vacancy_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage3Controller()->updateVacancy($req, $res, $args));
            $group->delete('/vacancies/{vacancy_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage3Controller()->deleteVacancy($req, $res, $args));
            $group->post('/vacancies/{vacancy_id}/apply', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage3Controller()->applyToVacancy($req, $res, $args));
            $group->get('/vacancies/{vacancy_id}/messages', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage3Controller()->listVacancyMessages($req, $res, $args));
            $group->post('/vacancies/{vacancy_id}/messages', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage3Controller()->postVacancyMessage($req, $res, $args));

            $group->get('/applications/profile', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->getCandidateProfile($req, $res));
            $group->put('/applications/profile', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->upsertCandidateProfile($req, $res));

            // S3.6 Alumni Management (/api/v1/alumni/*)
            $group->get('/alumni/batches', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->listAlumniBatches($req, $res));
            $group->post('/alumni/batches', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->createAlumniBatch($req, $res));
            $group->patch('/alumni/batches', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->updateAlumniBatch($req, $res));
            $group->patch('/alumni/batches/{batch_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage3Controller()->updateAlumniBatch($req, $res, $args));
            $group->get('/alumni/applications', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->listAlumniApplications($req, $res));
            $group->post('/alumni/applications', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->submitAlumniApplication($req, $res));
            $group->post('/alumni/applications/{application_id}/decide', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage3Controller()->decideAlumniApplication($req, $res, $args));
            $group->get('/alumni/directory', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage3Controller()->listAlumniDirectory($req, $res));

            // S4.1 Shared Self-Hosted 12-Context Thread Engine (/api/v1/threads*)
            $group->get('/threads', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage4Controller()->listThreads($req, $res));
            $group->post('/threads', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage4Controller()->createThread($req, $res));
            $group->get('/threads/{context_type}/{context_id}/messages', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->listThreadMessages($req, $res, $args));
            $group->post('/threads/{context_type}/{context_id}/messages', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->postThreadMessage($req, $res, $args));
            $group->patch('/threads/{context_type}/{context_id}/moderation', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->moderateThread($req, $res, $args));

            // S4.2 Clubs (5-Tab) & Events (5-Tab + Itineraries & DMS Galleries) Hubs
            $group->get('/clubs', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage4Controller()->listClubs($req, $res));
            $group->post('/clubs', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage4Controller()->createClub($req, $res));
            $group->patch('/clubs', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage4Controller()->updateClub($req, $res));
            $group->delete('/clubs', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage4Controller()->deleteClub($req, $res));
            $group->get('/clubs/{club_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->getClub($req, $res, $args));
            $group->patch('/clubs/{club_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->updateClub($req, $res, $args));
            $group->delete('/clubs/{club_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->deleteClub($req, $res, $args));
            $group->post('/clubs/{club_id}/join', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->joinClub($req, $res, $args));
            $group->delete('/clubs/{club_id}/members/{prime_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->removeClubMember($req, $res, $args));

            $group->get('/events', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage4Controller()->listEvents($req, $res));
            $group->post('/events', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage4Controller()->createEvent($req, $res));
            $group->patch('/events', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage4Controller()->updateEvent($req, $res));
            $group->delete('/events', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage4Controller()->deleteEvent($req, $res));
            $group->get('/events/{event_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->getEvent($req, $res, $args));
            $group->patch('/events/{event_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->updateEvent($req, $res, $args));
            $group->delete('/events/{event_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->deleteEvent($req, $res, $args));
            $group->post('/events/{event_id}/rsvp', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->rsvpEvent($req, $res, $args));
            $group->post('/events/{event_id}/itineraries', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->createEventItinerary($req, $res, $args));
            $group->patch('/events/{event_id}/itineraries', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->updateEventItinerary($req, $res, $args));
            $group->delete('/events/{event_id}/itineraries', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->deleteEventItinerary($req, $res, $args));
            $group->patch('/events/{event_id}/itineraries/{itinerary_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->updateEventItinerary($req, $res, $args));
            $group->delete('/events/{event_id}/itineraries/{itinerary_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->deleteEventItinerary($req, $res, $args));

            // S4.3 Discussion Polls (`ReviewDiscuss`, static /flagged before /{discuss_id}) & Flip-News Newspaper
            $group->get('/discuss/flagged', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage4Controller()->listFlaggedDiscussions($req, $res));
            $group->get('/discuss', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage4Controller()->listDiscussions($req, $res));
            $group->post('/discuss', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage4Controller()->createDiscussion($req, $res));
            $group->delete('/discuss', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage4Controller()->deleteDiscussion($req, $res));
            $group->get('/discuss/{discuss_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->getDiscussion($req, $res, $args));
            $group->delete('/discuss/{discuss_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->deleteDiscussion($req, $res, $args));
            $group->post('/discuss/{discuss_id}/vote', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->voteDiscussionPoll($req, $res, $args));
            $group->post('/discuss/{discuss_id}/favorite', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->toggleDiscussionFavorite($req, $res, $args));
            $group->post('/discuss/{discuss_id}/flag', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->flagDiscussion($req, $res, $args));
            $group->post('/discuss/{discuss_id}/moderate', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->moderateDiscussion($req, $res, $args));

            $group->get('/news', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage4Controller()->listNews($req, $res));
            $group->post('/news', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage4Controller()->createNews($req, $res));
            $group->patch('/news', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage4Controller()->updateNews($req, $res));
            $group->delete('/news', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage4Controller()->deleteNews($req, $res));
            $group->get('/news/{news_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->getNewsArticle($req, $res, $args));
            $group->patch('/news/{news_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->updateNews($req, $res, $args));
            $group->delete('/news/{news_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->deleteNews($req, $res, $args));
            $group->post('/news/{news_id}/moderate', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->moderateNews($req, $res, $args));
            $group->post('/news/{news_id}/like', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->toggleNewsLike($req, $res, $args));
            $group->post('/news/{news_id}/favorite', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->toggleNewsFavorite($req, $res, $args));

            // S4.4 Authenticated Guest School Reviews, 10 CMS Section Editors & Main `Google Schools` Lead Pipeline
            $group->post('/guest-schools/{guest_school_id}/reviews', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->createGuestSchoolReview($req, $res, $args));
            $group->put('/schools/{school_id}/microsite/{section}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->updateMicrositeSection($req, $res, $args));
            $group->get('/admin/google-schools', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage4Controller()->listGoogleSchoolLeads($req, $res));
            $group->post('/admin/google-schools', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage4Controller()->createGoogleSchoolLead($req, $res));
            $group->patch('/admin/google-schools', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage4Controller()->updateGoogleSchoolLead($req, $res));
            $group->patch('/admin/google-schools/{lead_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->updateGoogleSchoolLead($req, $res, $args));

            // S4.5 School Bus Fleet CRUD & Guardian-Opt-In `Locate My Child` (24h Rolling Retention)
            $group->get('/transit/buses', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage4Controller()->listBuses($req, $res));
            $group->post('/transit/buses', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage4Controller()->createBus($req, $res));
            $group->patch('/transit/buses', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage4Controller()->updateBus($req, $res));
            $group->delete('/transit/buses', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage4Controller()->deleteBus($req, $res));
            $group->get('/transit/buses/{bus_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->getBus($req, $res, $args));
            $group->patch('/transit/buses/{bus_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->updateBus($req, $res, $args));
            $group->delete('/transit/buses/{bus_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->deleteBus($req, $res, $args));
            $group->post('/transit/buses/{bus_id}/drivers', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->addBusDriver($req, $res, $args));
            $group->delete('/transit/buses/{bus_id}/drivers', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->removeBusDriver($req, $res, $args));
            $group->delete('/transit/buses/{bus_id}/drivers/{driver_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->removeBusDriver($req, $res, $args));
            $group->post('/transit/buses/{bus_id}/stops', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->addBusStop($req, $res, $args));
            $group->delete('/transit/buses/{bus_id}/stops', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->removeBusStop($req, $res, $args));
            $group->delete('/transit/buses/{bus_id}/stops/{stop_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->removeBusStop($req, $res, $args));
            $group->post('/transit/buses/{bus_id}/students', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->assignBusStudent($req, $res, $args));
            $group->delete('/transit/buses/{bus_id}/students', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->removeBusStudent($req, $res, $args));
            $group->delete('/transit/buses/{bus_id}/students/{student_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->removeBusStudent($req, $res, $args));
            $group->post('/transit/buses/{bus_id}/ping', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->pingBusLocation($req, $res, $args));

            $group->get('/transit/students/{student_id}/location-consent', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->getStudentLocationConsent($req, $res, $args));
            $group->patch('/transit/students/{student_id}/location-consent', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->updateStudentLocationConsent($req, $res, $args));
            $group->post('/transit/students/{student_id}/ping', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->pingStudentLocation($req, $res, $args));
            $group->get('/transit/locate/{student_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->locateStudent($req, $res, $args));

            // S4.6 Multi-Tier Approval Center, Founder Support Desk & API Diagnostics
            $group->get('/approvals', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage4Controller()->listApprovals($req, $res));
            $group->post('/approvals', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage4Controller()->createApprovalRequest($req, $res));
            $group->post('/approvals/{tier}/{item_id}/decide', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->decideApproval($req, $res, $args));

            $group->get('/support-desk', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage4Controller()->listSupportDesk($req, $res));
            $group->post('/support-desk', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage4Controller()->createSupportDeskTicket($req, $res));
            $group->patch('/support-desk', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage4Controller()->updateSupportDeskTicket($req, $res));
            $group->patch('/support-desk/{ticket_id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $stage4Controller()->updateSupportDeskTicket($req, $res, $args));

            $group->get('/diagnostics', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $stage4Controller()->diagnostics($req, $res));

            // Wave 1.5 ERP Masters (global defaults + per-school overrides, academic years, fee heads)
            $mastersController = static fn (): MastersController => new MastersController(new MastersService($dbProvider->pdo()));
            $group->get('/masters', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $mastersController()->listMasters($req, $res));
            $group->post('/masters/{category}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $mastersController()->upsertMasterValue($req, $res, $args));
            $group->patch('/masters/{category}/{id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $mastersController()->updateMasterValue($req, $res, $args));
            $group->delete('/masters/{category}/{id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $mastersController()->deleteMasterValue($req, $res, $args));
            $group->get('/academic-years', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $mastersController()->listAcademicYears($req, $res));
            $group->post('/academic-years', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $mastersController()->createAcademicYear($req, $res));
            $group->patch('/academic-years/{id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $mastersController()->updateAcademicYear($req, $res, $args));
            $group->post('/academic-years/{id}/activate', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $mastersController()->activateAcademicYear($req, $res, $args));
            $group->get('/fee-heads', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $mastersController()->listFeeHeads($req, $res));
            $group->post('/fee-heads', fn (ServerRequestInterface $req, ResponseInterface $res): ResponseInterface => $mastersController()->createFeeHead($req, $res));
            $group->patch('/fee-heads/{id}', fn (ServerRequestInterface $req, ResponseInterface $res, array $args): ResponseInterface => $mastersController()->updateFeeHead($req, $res, $args));
        })->add($authMiddleware);

        // Strict Slim 4 middleware stack (LIFO: CORS -> RequestTelemetry -> Error -> Routing -> BodyParsing)
        $logger = new JsonLogger($config->env);
        $sentry = new SentryReporter($config->sentryDsn, $config->env, $config->appVersion);

        $app->addBodyParsingMiddleware();
        $app->addRoutingMiddleware();

        $errorMiddleware = $app->addErrorMiddleware(
            displayErrorDetails: $config->debug,
            logErrors: true,
            logErrorDetails: true
        );
        $errorMiddleware->setDefaultErrorHandler(new AyaErrorHandler($responseFactory, $config, $logger, $sentry));

        $app->add(new RequestTelemetryMiddleware($logger));
        $app->add(new CorsMiddleware($config, $responseFactory));

        return $app;
    }
}
