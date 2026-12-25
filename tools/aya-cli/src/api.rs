use std::collections::{BTreeMap, HashSet};
use std::fmt;
use std::fs::File;
use std::io::{Read, Write};
use std::path::{Path, PathBuf};
use std::sync::OnceLock;
use std::time::{Duration, SystemTime, UNIX_EPOCH};

use serde::{Deserialize, Serialize};
use serde_json::{Map, Value, json};
use ureq::SendBody;
use ureq::http::{Method, Request};

use crate::net;
use crate::report::{EXIT_FAIL, EXIT_OK, EXIT_USAGE};

const RAW_INDEX: &str = include_str!(concat!(env!("OUT_DIR"), "/openapi-index.json"));
const MAX_BODY_BYTES: usize = 1_048_576; // 1 MiB
const MAX_MULTIPART_BYTES: usize = 10 * 1_048_576; // 10 MiB (matches AYA_DMS_MAX_UPLOAD_BYTES)
const MAX_DOWNLOAD_BYTES: usize = 25 * 1_048_576; // 25 MiB
const MAX_PREVIEW_CHARS: usize = 512;
const MAX_REF_DEPTH: usize = 8;

static INDEX_CACHE: OnceLock<Result<OpenApiIndex, String>> = OnceLock::new();

#[derive(Debug, Clone, Deserialize)]
pub struct OpenApiIndex {
    #[allow(dead_code)]
    pub openapi: String,
    #[allow(dead_code)]
    pub title: String,
    #[allow(dead_code)]
    pub version: String,
    #[allow(dead_code)]
    pub default_security: Value,
    pub components: Value,
    pub operations: Vec<Operation>,
}

#[derive(Debug, Clone, Deserialize)]
pub struct Operation {
    pub operation_id: String,
    pub method: String,
    pub path: String,
    pub tags: Vec<String>,
    pub summary: String,
    pub auth: String,
    pub path_params: Vec<Value>,
    pub query_params: Vec<Value>,
    pub header_params: Vec<Value>,
    pub request_body: Option<RequestBodyMeta>,
    pub responses: Value,
}

#[derive(Debug, Clone, Deserialize)]
pub struct RequestBodyMeta {
    #[allow(dead_code)]
    pub required: bool,
    pub content_types: Vec<String>,
    pub content: Value,
}

#[derive(Debug, Serialize)]
struct ListEntry {
    operation_id: String,
    method: String,
    path: String,
    auth: String,
    tags: Vec<String>,
    summary: String,
}

#[derive(Debug, Serialize)]
struct DescribeOutput {
    operation_id: String,
    method: String,
    path: String,
    auth: String,
    tags: Vec<String>,
    summary: String,
    content_type: Option<String>,
    path_params: Vec<Value>,
    query_params: Vec<Value>,
    header_params: Vec<Value>,
    request_body_schema: Option<Value>,
    responses: Value,
}

#[derive(Debug, Clone)]
pub struct CallArgs {
    pub operation_id: String,
    pub base_url: Option<String>,
    pub params: Vec<String>,
    pub queries: Vec<String>,
    pub headers: Vec<String>,
    pub body: Option<String>,
    pub forms: Vec<String>,
    pub out: Option<PathBuf>,
    pub force: bool,
    pub token_env: String,
    pub allow_insecure_http: bool,
    pub dry_run: bool,
    pub timeout_secs: u64,
    pub json: bool,
}

#[derive(Debug, Clone)]
pub struct TuiApiEntry {
    pub operation_id: String,
    pub method: String,
}

pub fn tui_list_operations(search: &str) -> Vec<TuiApiEntry> {
    let Ok(index) = load_index() else {
        return Vec::new();
    };
    let needle = search.trim().to_ascii_lowercase();
    index
        .operations
        .iter()
        .filter(|op| {
            if needle.is_empty() {
                return true;
            }
            op.operation_id.to_ascii_lowercase().contains(&needle)
                || op.path.to_ascii_lowercase().contains(&needle)
                || op.summary.to_ascii_lowercase().contains(&needle)
                || op
                    .tags
                    .iter()
                    .any(|t| t.to_ascii_lowercase().contains(&needle))
        })
        .map(|op| TuiApiEntry {
            operation_id: op.operation_id.clone(),
            method: op.method.clone(),
        })
        .collect()
}

pub fn tui_describe(operation_id: &str) -> Option<String> {
    let index = load_index().ok()?;
    let op = index
        .operations
        .iter()
        .find(|o| o.operation_id == operation_id)?;
    let d = build_describe_output(index, op);
    let mut lines = Vec::new();
    lines.push(format!("{} {}  [auth: {}]", d.method, d.path, d.auth));
    if !d.summary.is_empty() {
        lines.push(format!("Summary: {}", d.summary));
    }
    if !d.tags.is_empty() {
        lines.push(format!("Tags: {}", d.tags.join(", ")));
    }
    if let Some(ct) = &d.content_type {
        lines.push(format!("Content-Type: {ct}"));
    }
    append_tui_params(&mut lines, "Path Params", &d.path_params);
    append_tui_params(&mut lines, "Query Params", &d.query_params);
    append_tui_params(&mut lines, "Header Params", &d.header_params);
    if !d.responses.is_null()
        && let Some(map) = d.responses.as_object()
    {
        let mut codes: Vec<&str> = map.keys().map(String::as_str).collect();
        codes.sort_unstable();
        lines.push(format!("Responses: {}", codes.join(", ")));
    }
    Some(lines.join("\n"))
}

fn append_tui_params(lines: &mut Vec<String>, label: &str, params: &[Value]) {
    if params.is_empty() {
        return;
    }
    lines.push(String::new());
    lines.push(format!("{label}:"));
    for p in params {
        let name = p.get("name").and_then(Value::as_str).unwrap_or("?");
        let req = if p.get("required").and_then(Value::as_bool).unwrap_or(false) {
            "required"
        } else {
            "optional"
        };
        let ptype = format_param_type(p.get("schema"));
        lines.push(format!("  - {name} ({req}, {ptype})"));
    }
}

#[derive(Debug, PartialEq, Eq)]
struct ApiUsageError(String);

impl fmt::Display for ApiUsageError {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        f.write_str(&self.0)
    }
}

pub fn load_index() -> Result<&'static OpenApiIndex, String> {
    let res = INDEX_CACHE.get_or_init(|| {
        serde_json::from_str::<OpenApiIndex>(RAW_INDEX)
            .map_err(|e| format!("failed to parse embedded openapi-index.json: {e}"))
    });
    match res {
        Ok(idx) => Ok(idx),
        Err(err) => Err(err.clone()),
    }
}

pub fn run_list(
    tag: Option<&str>,
    method: Option<&str>,
    search: Option<&str>,
    json_out: bool,
) -> i32 {
    let index = match load_index() {
        Ok(idx) => idx,
        Err(err) => return emit_api_error(&err, json_out, EXIT_FAIL),
    };

    let tag_lc = tag.map(str::to_ascii_lowercase);
    let method_lc = method.map(str::to_ascii_lowercase);
    let search_lc = search.map(str::to_ascii_lowercase);

    let entries: Vec<ListEntry> = index
        .operations
        .iter()
        .filter(|op| {
            if let Some(ref t) = tag_lc
                && !op.tags.iter().any(|ot| ot.to_ascii_lowercase() == *t)
            {
                return false;
            }
            if let Some(ref m) = method_lc
                && op.method.to_ascii_lowercase() != *m
            {
                return false;
            }
            if let Some(ref s) = search_lc {
                let matches = op.operation_id.to_ascii_lowercase().contains(s)
                    || op.path.to_ascii_lowercase().contains(s)
                    || op.summary.to_ascii_lowercase().contains(s)
                    || op.tags.iter().any(|ot| ot.to_ascii_lowercase().contains(s));
                if !matches {
                    return false;
                }
            }
            true
        })
        .map(|op| ListEntry {
            operation_id: op.operation_id.clone(),
            method: op.method.clone(),
            path: op.path.clone(),
            auth: op.auth.clone(),
            tags: op.tags.clone(),
            summary: op.summary.clone(),
        })
        .collect();

    if json_out {
        match serde_json::to_string(&entries) {
            Ok(line) => {
                let mut out = std::io::stdout().lock();
                let _ = writeln!(out, "{line}");
            }
            Err(err) => return emit_api_error(&err.to_string(), true, EXIT_FAIL),
        }
        return EXIT_OK;
    }

    let color = crate::style::use_color_stdout();
    let mut out = std::io::stdout().lock();
    for entry in &entries {
        if color {
            let method = crate::style::method_label(&entry.method, true);
            let op_id = crate::style::bold_chalk(&format!("{:<34}", entry.operation_id), true);
            let auth = crate::style::auth_badge(&entry.auth, true);
            let summary = crate::style::muted(&entry.summary, true);
            let _ = writeln!(
                out,
                "  {method} {:<44} {op_id} {auth} {summary}",
                entry.path
            );
        } else {
            let _ = writeln!(
                out,
                "{:<7} {:<44} {:<34} [{}] {}",
                entry.method, entry.path, entry.operation_id, entry.auth, entry.summary
            );
        }
    }
    if color {
        let count_msg = format!("Showing {} operation(s)", entries.len());
        let hint = if let Some(first) = entries.first() {
            format!(" · try aya api describe {}", first.operation_id)
        } else {
            String::new()
        };
        let _ = writeln!(
            out,
            "  {}{}",
            crate::style::dim(&count_msg, true),
            crate::style::brass(&hint, true)
        );
    } else {
        let _ = writeln!(out, "{} operation(s)", entries.len());
    }
    EXIT_OK
}

pub fn run_describe(operation_id: &str, json_out: bool) -> i32 {
    let index = match load_index() {
        Ok(idx) => idx,
        Err(err) => return emit_api_error(&err, json_out, EXIT_FAIL),
    };

    let Some(op) = index
        .operations
        .iter()
        .find(|o| o.operation_id == operation_id)
    else {
        return emit_api_error(
            &format!("unknown operationId '{operation_id}'"),
            json_out,
            EXIT_USAGE,
        );
    };

    let described = build_describe_output(index, op);

    if json_out {
        match serde_json::to_string(&described) {
            Ok(line) => {
                let mut out = std::io::stdout().lock();
                let _ = writeln!(out, "{line}");
            }
            Err(err) => return emit_api_error(&err.to_string(), true, EXIT_FAIL),
        }
        return EXIT_OK;
    }

    let color = crate::style::use_color_stdout();
    let mut out = std::io::stdout().lock();
    let method = crate::style::method_label(&described.method, color);
    let op_id = crate::style::bold_chalk(&described.operation_id, color);
    let auth = crate::style::auth_badge(&described.auth, color);
    let _ = writeln!(out, "{method} {}  {op_id} {auth}", described.path);
    if !described.summary.is_empty() {
        let _ = writeln!(
            out,
            "{} {}",
            crate::style::dim("summary:", color),
            described.summary
        );
    }
    if let Some(ct) = &described.content_type {
        let _ = writeln!(out, "{} {ct}", crate::style::dim("content_type:", color));
    }
    print_param_section(&mut out, "path_params", &described.path_params, color);
    print_param_section(&mut out, "query_params", &described.query_params, color);
    print_param_section(&mut out, "header_params", &described.header_params, color);
    if let Some(schema) = &described.request_body_schema {
        let _ = writeln!(
            out,
            "{}",
            crate::style::brass("request_body_schema:", color)
        );
        let _ = writeln!(
            out,
            "{}",
            serde_json::to_string_pretty(schema).unwrap_or_default()
        );
    }
    let _ = writeln!(out, "{}", crate::style::brass("responses:", color));
    let _ = writeln!(
        out,
        "{}",
        serde_json::to_string_pretty(&described.responses).unwrap_or_default()
    );

    EXIT_OK
}

fn print_param_section(out: &mut impl Write, label: &str, params: &[Value], color: bool) {
    if params.is_empty() {
        return;
    }
    let _ = writeln!(out, "{}", crate::style::brass(&format!("{label}:"), color));
    if !color {
        let _ = writeln!(
            out,
            "  {}",
            serde_json::to_string(params).unwrap_or_default()
        );
        return;
    }
    let name_w = params
        .iter()
        .filter_map(|p| p.get("name").and_then(Value::as_str).map(str::len))
        .max()
        .unwrap_or(8)
        .max(8);
    for p in params {
        let name = p.get("name").and_then(Value::as_str).unwrap_or("?");
        let required = p.get("required").and_then(Value::as_bool).unwrap_or(false);
        let req_label = if required {
            crate::style::brass("required", true)
        } else {
            crate::style::muted("optional", true)
        };
        let ptype = format_param_type(p.get("schema"));
        let _ = writeln!(
            out,
            "  {}  {req_label}  {}",
            crate::style::bold_chalk(&format!("{name:<name_w$}"), true),
            crate::style::dim(&ptype, true)
        );
    }
}

fn format_param_type(schema: Option<&Value>) -> String {
    let Some(s) = schema else {
        return "any".to_string();
    };
    match s.get("type") {
        Some(Value::String(t)) => t.clone(),
        Some(Value::Array(arr)) => arr
            .iter()
            .filter_map(Value::as_str)
            .collect::<Vec<_>>()
            .join(" | "),
        _ => "any".to_string(),
    }
}

fn build_describe_output(index: &OpenApiIndex, op: &Operation) -> DescribeOutput {
    let root = json!({ "components": index.components });

    let mut visited = HashSet::new();
    let path_params = op
        .path_params
        .iter()
        .map(|v| resolve_refs(&root, v, &mut visited, 0))
        .collect();
    let query_params = op
        .query_params
        .iter()
        .map(|v| resolve_refs(&root, v, &mut visited, 0))
        .collect();
    let header_params = op
        .header_params
        .iter()
        .map(|v| resolve_refs(&root, v, &mut visited, 0))
        .collect();

    let (content_type, request_body_schema) = match &op.request_body {
        Some(rb) => {
            let ct = if rb.content_types.iter().any(|c| c == "application/json") {
                Some("application/json".to_string())
            } else {
                rb.content_types.first().cloned()
            };
            let schema = ct
                .as_ref()
                .and_then(|c| rb.content.get(c))
                .and_then(|media| media.get("schema"))
                .map(|s| resolve_refs(&root, s, &mut visited, 0));
            (ct, schema)
        }
        None => (None, None),
    };

    let responses = resolve_refs(&root, &op.responses, &mut visited, 0);

    DescribeOutput {
        operation_id: op.operation_id.clone(),
        method: op.method.clone(),
        path: op.path.clone(),
        auth: op.auth.clone(),
        tags: op.tags.clone(),
        summary: op.summary.clone(),
        content_type,
        path_params,
        query_params,
        header_params,
        request_body_schema,
        responses,
    }
}

pub fn resolve_json_pointer<'a>(root: &'a Value, pointer: &str) -> Option<&'a Value> {
    if pointer == "#" {
        return Some(root);
    }
    let rest = pointer.strip_prefix("#/")?;
    let mut current = root;
    for raw_token in rest.split('/') {
        let token = unescape_json_pointer_token(raw_token);
        match current {
            Value::Object(map) => {
                current = map.get(&token)?;
            }
            Value::Array(arr) => {
                let idx: usize = token.parse().ok()?;
                current = arr.get(idx)?;
            }
            _ => return None,
        }
    }
    Some(current)
}

fn unescape_json_pointer_token(token: &str) -> String {
    let mut out = String::with_capacity(token.len());
    let mut chars = token.chars().peekable();
    while let Some(c) = chars.next() {
        if c == '~' {
            match chars.peek().copied() {
                Some('1') => {
                    let _ = chars.next();
                    out.push('/');
                }
                Some('0') => {
                    let _ = chars.next();
                    out.push('~');
                }
                _ => out.push('~'),
            }
        } else {
            out.push(c);
        }
    }
    out
}

pub fn resolve_refs(
    root: &Value,
    val: &Value,
    visited: &mut HashSet<String>,
    depth: usize,
) -> Value {
    match val {
        Value::Object(map) => {
            if let Some(Value::String(ref_str)) = map.get("$ref")
                && ref_str.starts_with("#/")
            {
                if depth >= MAX_REF_DEPTH || visited.contains(ref_str) {
                    return json!({ "$circular": ref_str });
                }
                if let Some(target) = resolve_json_pointer(root, ref_str) {
                    visited.insert(ref_str.clone());
                    let mut resolved = resolve_refs(root, target, visited, depth + 1);
                    visited.remove(ref_str);

                    if map.len() > 1
                        && let Value::Object(ref mut target_obj) = resolved
                    {
                        for (k, v) in map {
                            if k != "$ref" && !target_obj.contains_key(k) {
                                target_obj.insert(k.clone(), resolve_refs(root, v, visited, depth));
                            }
                        }
                    }
                    return resolved;
                }
            }

            let mut out = Map::with_capacity(map.len());
            for (k, v) in map {
                out.insert(k.clone(), resolve_refs(root, v, visited, depth));
            }
            Value::Object(out)
        }
        Value::Array(arr) => Value::Array(
            arr.iter()
                .map(|item| resolve_refs(root, item, visited, depth))
                .collect(),
        ),
        other => other.clone(),
    }
}

pub fn run_call(args: &CallArgs) -> i32 {
    let index = match load_index() {
        Ok(idx) => idx,
        Err(err) => return emit_api_error(&err, args.json, EXIT_FAIL),
    };

    let (prepared, payload) = match prepare_call(index, args) {
        Ok(p) => p,
        Err(ApiUsageError(msg)) => return emit_api_error(&msg, args.json, EXIT_USAGE),
    };

    if args.dry_run {
        return emit_json_or_pretty(&payload, args.json, EXIT_OK);
    }

    let (resp_payload, code) =
        execute_prepared(prepared, args.timeout_secs, args.out.as_deref(), args.force);
    emit_json_or_pretty(&resp_payload, args.json, code)
}

#[derive(Debug)]
struct PreparedRequest {
    method: String,
    url: String,
    headers: Vec<(String, String)>,
    body_bytes: Option<Vec<u8>>,
}

fn prepare_call(
    index: &OpenApiIndex,
    args: &CallArgs,
) -> Result<(PreparedRequest, Value), ApiUsageError> {
    if args.timeout_secs == 0 {
        return Err(ApiUsageError("--timeout-secs must be >= 1".to_string()));
    }

    let Some(op) = index
        .operations
        .iter()
        .find(|o| o.operation_id == args.operation_id)
    else {
        return Err(ApiUsageError(format!(
            "unknown operationId '{}'",
            args.operation_id
        )));
    };

    // Base URL resolution: explicit --base-url or AYA_API_BASE_URL (never silent prod default).
    let raw_base = match args.base_url.as_deref().map(str::trim) {
        Some(b) if !b.is_empty() => b.to_string(),
        _ => match std::env::var("AYA_API_BASE_URL") {
            Ok(v) if !v.trim().is_empty() => v.trim().to_string(),
            _ => {
                return Err(ApiUsageError(
                    "missing --base-url (or AYA_API_BASE_URL env var)".to_string(),
                ));
            }
        },
    };

    let normalized = net::normalize_url(&raw_base)
        .and_then(|u| u.with_stripped_api_suffix())
        .map_err(|e| ApiUsageError(e.to_string()))?;

    // Plaintext Bearer / credential endpoint guard.
    let is_credential_op = matches!(
        op.operation_id.as_str(),
        "login" | "loginOidc" | "registerAccount" | "completeRegistration" | "exchangePairingToken"
    );
    if normalized.scheme == "http"
        && (op.auth == "bearer" || is_credential_op)
        && !net::is_loopback_host(&normalized.host)
        && !args.allow_insecure_http
    {
        return Err(ApiUsageError(
            "refusing plaintext http:// for authenticated or credential operation (use https://, loopback, or pass --allow-insecure-http)".to_string(),
        ));
    }

    // Path parameters
    let declared_path_params: HashSet<&str> = op
        .path_params
        .iter()
        .filter_map(|p| p.get("name").and_then(Value::as_str))
        .collect();
    let mut provided_params: BTreeMap<String, String> = BTreeMap::new();
    for raw in &args.params {
        let (k, v) = parse_kv(raw, "--param")?;
        if !declared_path_params.contains(k.as_str()) {
            return Err(ApiUsageError(format!(
                "unknown path parameter '{k}' for operation '{}'",
                op.operation_id
            )));
        }
        if v.is_empty() || v == "." || v == ".." {
            return Err(ApiUsageError(format!(
                "invalid path parameter value for '{k}' (empty, '.', and '..' are forbidden)"
            )));
        }
        provided_params.insert(k, v);
    }

    for p in &op.path_params {
        let Some(name) = p.get("name").and_then(Value::as_str) else {
            continue;
        };
        let required = p.get("required").and_then(Value::as_bool).unwrap_or(true);
        if required && !provided_params.contains_key(name) {
            return Err(ApiUsageError(format!(
                "missing required path parameter '{name}' (--param {name}=<value>)"
            )));
        }
    }

    let mut substituted_path = op.path.clone();
    for (k, v) in &provided_params {
        let placeholder = format!("{{{k}}}");
        let encoded = percent_encode_unreserved(v);
        substituted_path = substituted_path.replace(&placeholder, &encoded);
    }
    if substituted_path.contains('{') || substituted_path.contains('}') {
        return Err(ApiUsageError(format!(
            "unresolved path template placeholder in '{substituted_path}'"
        )));
    }

    // Query parameters
    let mut query_pairs = Vec::new();
    for raw in &args.queries {
        let (k, v) = parse_kv(raw, "--query")?;
        if contains_header_control_chars(&k) || contains_header_control_chars(&v) {
            return Err(ApiUsageError(
                "--query contains forbidden control characters".to_string(),
            ));
        }
        query_pairs.push(format!(
            "{}={}",
            percent_encode_unreserved(&k),
            percent_encode_unreserved(&v)
        ));
    }

    let full_url = if query_pairs.is_empty() {
        format!("{}{}", normalized.base_url, substituted_path)
    } else {
        format!(
            "{}{}?{}",
            normalized.base_url,
            substituted_path,
            query_pairs.join("&")
        )
    };

    // Header parameters (strictly restricted to spec-declared header_params)
    let declared_headers: BTreeMap<String, String> = op
        .header_params
        .iter()
        .filter_map(|p| p.get("name").and_then(Value::as_str))
        .map(|name| (name.to_ascii_lowercase(), name.to_string()))
        .collect();

    let mut req_headers: Vec<(String, String)> =
        vec![("Accept".to_string(), "application/json".to_string())];
    let mut dry_headers: BTreeMap<String, String> = BTreeMap::new();
    dry_headers.insert("Accept".to_string(), "application/json".to_string());

    for raw in &args.headers {
        let (k, v) = parse_kv(raw, "--header")?;
        if contains_header_control_chars(&k) || contains_header_control_chars(&v) {
            return Err(ApiUsageError(
                "--header contains forbidden CR, LF, or NUL character".to_string(),
            ));
        }
        let k_lc = k.to_ascii_lowercase();
        if matches!(k_lc.as_str(), "authorization" | "host" | "content-length") {
            return Err(ApiUsageError(format!(
                "override of reserved header '{k}' via --header is forbidden"
            )));
        }
        let Some(canonical_name) = declared_headers.get(&k_lc) else {
            return Err(ApiUsageError(format!(
                "header '{k}' is not declared in operation '{}' header_params",
                op.operation_id
            )));
        };
        req_headers.push((canonical_name.clone(), v.clone()));
        let preview_val = if is_sensitive_header(&k_lc) {
            "<redacted>".to_string()
        } else {
            v
        };
        dry_headers.insert(canonical_name.clone(), preview_val);
    }

    // Token validation
    if !is_valid_env_var_name(&args.token_env) {
        return Err(ApiUsageError(format!(
            "invalid --token-env '{}' (expected ^[A-Za-z_][A-Za-z0-9_]*$)",
            args.token_env
        )));
    }
    if op.auth == "bearer" {
        if args.dry_run {
            if let Ok(tok) = std::env::var(&args.token_env)
                && contains_header_control_chars(&tok)
            {
                return Err(ApiUsageError(format!(
                    "token in '{}' contains forbidden CR, LF, or NUL characters",
                    args.token_env
                )));
            }
            dry_headers.insert("Authorization".to_string(), "Bearer <redacted>".to_string());
        } else {
            let tok = std::env::var(&args.token_env).map_err(|_| {
                ApiUsageError(format!(
                    "missing auth token in environment variable '{}'",
                    args.token_env
                ))
            })?;
            if tok.trim().is_empty() {
                return Err(ApiUsageError(format!(
                    "empty auth token in environment variable '{}'",
                    args.token_env
                )));
            }
            if contains_header_control_chars(&tok) {
                return Err(ApiUsageError(format!(
                    "token in '{}' contains forbidden CR, LF, or NUL characters",
                    args.token_env
                )));
            }
            req_headers.push(("Authorization".to_string(), format!("Bearer {tok}")));
            dry_headers.insert("Authorization".to_string(), "Bearer <redacted>".to_string());
        }
    }

    // Request body / multipart --form guard
    if args.body.is_some() && !args.forms.is_empty() {
        return Err(ApiUsageError(
            "cannot combine --body and --form on the same request".to_string(),
        ));
    }

    if let Some(out_path) = &args.out {
        if out_path.as_os_str().is_empty() {
            return Err(ApiUsageError(
                "--out requires a non-empty file path".to_string(),
            ));
        }
        if out_path.is_dir() {
            return Err(ApiUsageError(format!(
                "--out '{}' is a directory; pass a file path",
                out_path.display()
            )));
        }
        if out_path.exists() && !args.force {
            return Err(ApiUsageError(format!(
                "--out '{}' already exists (pass --force to overwrite)",
                out_path.display()
            )));
        }
    }

    let (body_bytes, body_json_preview) = if !args.forms.is_empty() {
        let (raw, content_type, preview) = build_multipart_body(&args.forms)?;
        req_headers.push(("Content-Type".to_string(), content_type.clone()));
        dry_headers.insert("Content-Type".to_string(), content_type);
        (Some(raw), Some(preview))
    } else {
        if let Some(rb) = &op.request_body {
            let only_multipart = rb.content_types.iter().any(|c| c == "multipart/form-data")
                && !rb.content_types.iter().any(|c| c == "application/json");
            if only_multipart {
                return Err(ApiUsageError(format!(
                    "operation '{}' requires multipart/form-data upload; pass --form KEY=@file (or KEY=value)",
                    op.operation_id
                )));
            }
        }
        match args.body.as_deref() {
            Some(spec) => {
                let raw_bytes = load_bounded_body(spec)?;
                let parsed: Value = serde_json::from_slice(&raw_bytes)
                    .map_err(|e| ApiUsageError(format!("--body is not valid JSON: {e}")))?;
                req_headers.push(("Content-Type".to_string(), "application/json".to_string()));
                dry_headers.insert("Content-Type".to_string(), "application/json".to_string());
                (Some(raw_bytes), Some(redact_sensitive_json(parsed)))
            }
            None => (None, None),
        }
    };

    let body_len = body_bytes.as_ref().map_or(0, Vec::len);
    let dry_payload = json!({
        "dry_run": true,
        "operation_id": op.operation_id,
        "method": op.method,
        "url": full_url,
        "headers": dry_headers,
        "body_bytes": body_len,
        "body": body_json_preview,
    });

    Ok((
        PreparedRequest {
            method: op.method.clone(),
            url: full_url,
            headers: req_headers,
            body_bytes,
        },
        dry_payload,
    ))
}

fn execute_prepared(
    prep: PreparedRequest,
    timeout_secs: u64,
    out_path: Option<&Path>,
    force: bool,
) -> (Value, i32) {
    let method = match Method::from_bytes(prep.method.as_bytes()) {
        Ok(m) => m,
        Err(err) => {
            return (
                json!({ "ok": false, "error": format!("invalid HTTP method: {err}") }),
                EXIT_FAIL,
            );
        }
    };

    let mut builder = Request::builder().method(method).uri(&prep.url);
    for (k, v) in &prep.headers {
        builder = builder.header(k.as_str(), v.as_str());
    }

    let req = match prep.body_bytes {
        Some(bytes) => builder.body(SendBody::from_owned_reader(std::io::Cursor::new(bytes))),
        None => builder.body(SendBody::none()),
    };

    let req = match req {
        Ok(r) => r,
        Err(err) => {
            return (
                json!({ "ok": false, "error": format!("failed to build request: {err}") }),
                EXIT_FAIL,
            );
        }
    };

    let agent = net::build_agent(Duration::from_secs(timeout_secs));
    let mut resp = match agent.run(req) {
        Ok(r) => r,
        Err(err) => {
            return (
                json!({
                    "ok": false,
                    "error": net::format_ureq_error(&err),
                }),
                EXIT_FAIL,
            );
        }
    };

    let status = resp.status().as_u16();
    let content_type_raw = resp
        .headers()
        .get("content-type")
        .and_then(|v| v.to_str().ok())
        .unwrap_or("")
        .to_string();
    let media_type = content_type_raw
        .split(';')
        .next()
        .unwrap_or("")
        .trim()
        .to_ascii_lowercase();
    let content_length = resp
        .headers()
        .get("content-length")
        .and_then(|v| v.to_str().ok())
        .and_then(|s| s.trim().parse::<u64>().ok());

    // Inspect Content-Type BEFORE draining stream: save to --out if requested, else decline binary.
    if is_binary_content_type(&media_type) {
        if let Some(dest) = out_path {
            if !(200..300).contains(&status) {
                return (
                    json!({
                        "status": status,
                        "ok": false,
                        "content_type": content_type_raw,
                        "error": "refusing to write non-2xx response to --out",
                    }),
                    EXIT_FAIL,
                );
            }
            return save_binary_response(
                &mut resp,
                dest,
                force,
                status,
                &content_type_raw,
                MAX_DOWNLOAD_BYTES,
            );
        }
        return (
            json!({
                "status": status,
                "ok": false,
                "content_type": content_type_raw,
                "content_length": content_length,
                "binary_declined": true,
            }),
            EXIT_FAIL,
        );
    }

    if let Some(dest) = out_path
        && (200..300).contains(&status)
    {
        return save_binary_response(
            &mut resp,
            dest,
            force,
            status,
            &content_type_raw,
            MAX_DOWNLOAD_BYTES,
        );
    }

    // 204 No Content and 304 Not Modified carry no body.
    if status == 204 || status == 304 {
        return (
            json!({
                "status": status,
                "ok": true,
                "content_type": if content_type_raw.is_empty() { Value::Null } else { Value::String(content_type_raw) },
                "body": Value::Null,
            }),
            EXIT_OK,
        );
    }

    let bytes = match net::read_bounded(&mut resp, MAX_BODY_BYTES) {
        Ok(b) => b,
        Err(net::NetError::TooLarge { max_bytes }) => {
            return (
                json!({
                    "status": status,
                    "ok": false,
                    "error": "response_too_large",
                    "max_bytes": max_bytes,
                }),
                EXIT_FAIL,
            );
        }
        Err(err) => {
            return (
                json!({
                    "status": status,
                    "ok": false,
                    "error": err.to_string(),
                }),
                EXIT_FAIL,
            );
        }
    };

    if bytes.is_empty() {
        let ok = (200..300).contains(&status);
        return (
            json!({
                "status": status,
                "ok": ok,
                "content_type": if content_type_raw.is_empty() { Value::Null } else { Value::String(content_type_raw) },
                "body": Value::Null,
            }),
            if ok { EXIT_OK } else { EXIT_FAIL },
        );
    }

    let expects_json = media_type == "application/json" || media_type.ends_with("+json");
    if expects_json && let Ok(parsed) = serde_json::from_slice::<Value>(&bytes) {
        let ok = (200..300).contains(&status);
        return (
            json!({
                "status": status,
                "ok": ok,
                "content_type": content_type_raw,
                "body": parsed,
            }),
            if ok { EXIT_OK } else { EXIT_FAIL },
        );
    }

    // Non-JSON / HTML response (including unexpected 200 text/html SPA fallbacks and 5xx pages)
    let lossy = String::from_utf8_lossy(&bytes);
    let preview: String = net::strip_control_chars(&lossy, MAX_PREVIEW_CHARS)
        .chars()
        .take(MAX_PREVIEW_CHARS)
        .collect();
    (
        json!({
            "status": status,
            "ok": false,
            "content_type": if content_type_raw.is_empty() { Value::Null } else { Value::String(content_type_raw) },
            "body_preview": preview,
        }),
        EXIT_FAIL,
    )
}

fn sanitize_multipart_token(raw: &str) -> String {
    raw.chars()
        .filter(|c| !matches!(c, '"' | '\r' | '\n' | '\0'))
        .collect()
}

fn infer_mime_type(path: &Path) -> &'static str {
    let ext = path
        .extension()
        .and_then(|e| e.to_str())
        .map(str::to_ascii_lowercase);
    match ext.as_deref() {
        Some("pdf") => "application/pdf",
        Some("csv") => "text/csv",
        Some("txt") => "text/plain",
        Some("json") => "application/json",
        Some("png") => "image/png",
        Some("jpg" | "jpeg") => "image/jpeg",
        Some("webp") => "image/webp",
        Some("gif") => "image/gif",
        Some("svg") => "image/svg+xml",
        Some("zip") => "application/zip",
        _ => "application/octet-stream",
    }
}

fn build_multipart_body(forms: &[String]) -> Result<(Vec<u8>, String, Value), ApiUsageError> {
    let nanos = SystemTime::now()
        .duration_since(UNIX_EPOCH)
        .map_or(0, |d| d.as_nanos());
    let boundary = format!("aya-cli-{}-{nanos}", std::process::id());
    let closing = format!("--{boundary}--\r\n");
    let mut body = Vec::new();
    let mut preview_fields = Map::new();

    for raw in forms {
        let (field_name, value) = parse_kv(raw, "--form")?;
        if contains_header_control_chars(&field_name) {
            return Err(ApiUsageError(
                "--form field name contains forbidden control characters".to_string(),
            ));
        }
        let safe_name = sanitize_multipart_token(&field_name);
        if safe_name.is_empty() {
            return Err(ApiUsageError(
                "--form field name is empty after sanitization".to_string(),
            ));
        }

        let part_prefix = format!("--{boundary}\r\n");
        if let Some(path_str) = value.strip_prefix('@') {
            if path_str.is_empty() {
                return Err(ApiUsageError(
                    "--form KEY=@<file> requires a file path".to_string(),
                ));
            }
            let path = Path::new(path_str);
            let file_name = path
                .file_name()
                .and_then(|n| n.to_str())
                .map(sanitize_multipart_token)
                .filter(|n| !n.is_empty())
                .unwrap_or_else(|| "upload.bin".to_string());
            let mime = infer_mime_type(path);
            let part_header = format!(
                "{part_prefix}Content-Disposition: form-data; name=\"{safe_name}\"; filename=\"{file_name}\"\r\n\
                 Content-Type: {mime}\r\n\r\n"
            );
            let overhead = body
                .len()
                .saturating_add(part_header.len())
                .saturating_add(2)
                .saturating_add(closing.len());
            if overhead > MAX_MULTIPART_BYTES {
                return Err(ApiUsageError(format!(
                    "--form payload exceeds {MAX_MULTIPART_BYTES} byte limit"
                )));
            }
            let remaining = MAX_MULTIPART_BYTES - overhead;
            let file = File::open(path).map_err(|e| {
                ApiUsageError(format!("failed to open --form file '{path_str}': {e}"))
            })?;
            let mut file_bytes = Vec::new();
            file.take((remaining + 1) as u64)
                .read_to_end(&mut file_bytes)
                .map_err(|e| {
                    ApiUsageError(format!("failed to read --form file '{path_str}': {e}"))
                })?;
            if file_bytes.len() > remaining {
                return Err(ApiUsageError(format!(
                    "--form payload exceeds {MAX_MULTIPART_BYTES} byte limit"
                )));
            }
            body.extend_from_slice(part_header.as_bytes());
            body.extend_from_slice(&file_bytes);
            body.extend_from_slice(b"\r\n");
            preview_fields.insert(
                field_name,
                json!({ "file": file_name, "content_type": mime, "bytes": file_bytes.len() }),
            );
        } else {
            let part_header = format!(
                "{part_prefix}Content-Disposition: form-data; name=\"{safe_name}\"\r\n\r\n"
            );
            let val_bytes = value.as_bytes();
            let projected = body
                .len()
                .saturating_add(part_header.len())
                .saturating_add(val_bytes.len())
                .saturating_add(2)
                .saturating_add(closing.len());
            if projected > MAX_MULTIPART_BYTES {
                return Err(ApiUsageError(format!(
                    "--form payload exceeds {MAX_MULTIPART_BYTES} byte limit"
                )));
            }
            body.extend_from_slice(part_header.as_bytes());
            body.extend_from_slice(val_bytes);
            body.extend_from_slice(b"\r\n");
            let preview_val = if is_sensitive_json_key(&field_name) {
                Value::String("<redacted>".to_string())
            } else {
                Value::String(value)
            };
            preview_fields.insert(field_name, preview_val);
        }
    }

    body.extend_from_slice(closing.as_bytes());
    let content_type = format!("multipart/form-data; boundary={boundary}");
    Ok((body, content_type, Value::Object(preview_fields)))
}

fn save_binary_response(
    resp: &mut ureq::http::Response<ureq::Body>,
    dest: &Path,
    force: bool,
    status: u16,
    content_type_raw: &str,
    max_bytes: usize,
) -> (Value, i32) {
    if dest.exists() && !force {
        return (
            json!({
                "status": status,
                "ok": false,
                "error": format!("destination '{}' already exists (pass --force)", dest.display()),
            }),
            EXIT_FAIL,
        );
    }

    let parent = dest
        .parent()
        .filter(|p| !p.as_os_str().is_empty())
        .unwrap_or_else(|| Path::new("."));
    let nanos = SystemTime::now()
        .duration_since(UNIX_EPOCH)
        .map_or(0, |d| d.as_nanos());
    let tmp_path = parent.join(format!(".aya-dl-{}-{nanos}.tmp", std::process::id()));

    // Stream straight to disk in 64 KiB chunks (no 25 MiB Vec<u8> spike in RAM).
    let stream_res = (|| -> Result<u64, Result<usize, std::io::Error>> {
        let mut out_file = File::create(&tmp_path).map_err(Err)?;
        let mut reader = resp.body_mut().as_reader();
        let mut buf = [0_u8; 64 * 1024];
        let mut total: u64 = 0;
        let limit = max_bytes as u64;
        loop {
            let n = reader.read(&mut buf).map_err(Err)?;
            if n == 0 {
                break;
            }
            total = total.saturating_add(n as u64);
            if total > limit {
                return Err(Ok(max_bytes));
            }
            out_file.write_all(&buf[..n]).map_err(Err)?;
        }
        out_file.sync_all().map_err(Err)?;
        std::fs::rename(&tmp_path, dest).map_err(Err)?;
        Ok(total)
    })();

    let bytes_written = match stream_res {
        Ok(n) => n,
        Err(Ok(limit)) => {
            let _ = std::fs::remove_file(&tmp_path);
            return (
                json!({
                    "status": status,
                    "ok": false,
                    "error": "download_too_large",
                    "max_bytes": limit,
                }),
                EXIT_FAIL,
            );
        }
        Err(Err(err)) => {
            let _ = std::fs::remove_file(&tmp_path);
            return (
                json!({
                    "status": status,
                    "ok": false,
                    "error": format!("failed to save output file: {err}"),
                }),
                EXIT_FAIL,
            );
        }
    };

    (
        json!({
            "status": status,
            "ok": true,
            "content_type": if content_type_raw.is_empty() { Value::Null } else { Value::String(content_type_raw.to_string()) },
            "bytes_written": bytes_written,
            "saved_to": dest.display().to_string(),
        }),
        EXIT_OK,
    )
}

fn is_binary_content_type(media_type: &str) -> bool {
    media_type == "application/octet-stream"
        || media_type == "application/pdf"
        || media_type == "application/zip"
        || media_type.starts_with("image/")
        || media_type.starts_with("video/")
        || media_type.starts_with("audio/")
}

fn load_bounded_body(spec: &str) -> Result<Vec<u8>, ApiUsageError> {
    if spec == "-" {
        let stdin = std::io::stdin();
        let mut handle = stdin.lock().take((MAX_BODY_BYTES + 1) as u64);
        let mut buf = Vec::new();
        handle
            .read_to_end(&mut buf)
            .map_err(|e| ApiUsageError(format!("failed to read stdin body: {e}")))?;
        if buf.len() > MAX_BODY_BYTES {
            return Err(ApiUsageError(format!(
                "stdin body exceeds {MAX_BODY_BYTES} byte limit"
            )));
        }
        return Ok(buf);
    }

    if let Some(path) = spec.strip_prefix('@') {
        if path.is_empty() {
            return Err(ApiUsageError(
                "--body @<file> requires a file path".to_string(),
            ));
        }
        let file = File::open(path)
            .map_err(|e| ApiUsageError(format!("failed to open body file '{path}': {e}")))?;
        let mut handle = file.take((MAX_BODY_BYTES + 1) as u64);
        let mut buf = Vec::new();
        handle
            .read_to_end(&mut buf)
            .map_err(|e| ApiUsageError(format!("failed to read body file '{path}': {e}")))?;
        if buf.len() > MAX_BODY_BYTES {
            return Err(ApiUsageError(format!(
                "body file '{path}' exceeds {MAX_BODY_BYTES} byte limit"
            )));
        }
        return Ok(buf);
    }

    let bytes = spec.as_bytes();
    if bytes.len() > MAX_BODY_BYTES {
        return Err(ApiUsageError(format!(
            "inline --body exceeds {MAX_BODY_BYTES} byte limit"
        )));
    }
    Ok(bytes.to_vec())
}

fn parse_kv(raw: &str, flag: &str) -> Result<(String, String), ApiUsageError> {
    let Some((k, v)) = raw.split_once('=') else {
        return Err(ApiUsageError(format!(
            "{flag} '{raw}' must be in KEY=VALUE format"
        )));
    };
    if k.is_empty() {
        return Err(ApiUsageError(format!("{flag} '{raw}' has an empty key")));
    }
    Ok((k.to_string(), v.to_string()))
}

fn is_sensitive_header(name_lc: &str) -> bool {
    name_lc.contains("signature")
        || name_lc.contains("secret")
        || name_lc.contains("token")
        || name_lc.contains("key")
        || name_lc == "cookie"
        || name_lc == "set-cookie"
}

fn is_sensitive_json_key(key: &str) -> bool {
    let k = key.to_ascii_lowercase();
    matches!(
        k.as_str(),
        "password"
            | "new_password"
            | "current_password"
            | "passwd"
            | "secret"
            | "client_secret"
            | "token"
            | "access_token"
            | "refresh_token"
            | "id_token"
            | "otp"
            | "pin"
            | "api_key"
            | "webhook_secret"
    )
}

fn redact_sensitive_json(value: Value) -> Value {
    match value {
        Value::Object(map) => Value::Object(
            map.into_iter()
                .map(|(k, v)| {
                    if is_sensitive_json_key(&k) && !v.is_null() {
                        (k, Value::String("<redacted>".to_string()))
                    } else {
                        (k, redact_sensitive_json(v))
                    }
                })
                .collect(),
        ),
        Value::Array(items) => Value::Array(items.into_iter().map(redact_sensitive_json).collect()),
        other => other,
    }
}

fn contains_header_control_chars(s: &str) -> bool {
    s.bytes().any(|b| b == b'\r' || b == b'\n' || b == 0)
}

fn is_valid_env_var_name(name: &str) -> bool {
    let mut bytes = name.bytes();
    let Some(first) = bytes.next() else {
        return false;
    };
    if !(first.is_ascii_alphabetic() || first == b'_') {
        return false;
    }
    bytes.all(|b| b.is_ascii_alphanumeric() || b == b'_')
}

pub fn percent_encode_unreserved(input: &str) -> String {
    const HEX: &[u8; 16] = b"0123456789ABCDEF";
    let mut out = String::with_capacity(input.len());
    for &b in input.as_bytes() {
        if b.is_ascii_alphanumeric() || matches!(b, b'-' | b'.' | b'_' | b'~') {
            out.push(b as char);
        } else {
            out.push('%');
            out.push(HEX[(b >> 4) as usize] as char);
            out.push(HEX[(b & 0x0f) as usize] as char);
        }
    }
    out
}

fn emit_api_error(message: &str, json_out: bool, exit_code: i32) -> i32 {
    if json_out {
        let payload = json!({ "ok": false, "error": message });
        let mut out = std::io::stdout().lock();
        let _ = writeln!(out, "{payload}");
    } else {
        let mut err = std::io::stderr().lock();
        let _ = writeln!(err, "error (api): {message}");
    }
    exit_code
}

fn emit_json_or_pretty(payload: &Value, json_out: bool, exit_code: i32) -> i32 {
    let mut out = std::io::stdout().lock();
    if json_out {
        let _ = writeln!(out, "{payload}");
    } else {
        let formatted =
            serde_json::to_string_pretty(payload).unwrap_or_else(|_| payload.to_string());
        let _ = writeln!(out, "{formatted}");
    }
    exit_code
}

#[cfg(test)]
mod tests {
    use super::*;
    use std::net::TcpListener;
    use std::thread;

    fn base_call_args(op: &str, base_url: &str) -> CallArgs {
        CallArgs {
            operation_id: op.to_string(),
            base_url: Some(base_url.to_string()),
            params: Vec::new(),
            queries: Vec::new(),
            headers: Vec::new(),
            body: None,
            forms: Vec::new(),
            out: None,
            force: false,
            token_env: "AYA_TEST_TOKEN_UNUSED".to_string(),
            allow_insecure_http: false,
            dry_run: false,
            timeout_secs: 5,
            json: true,
        }
    }

    #[test]
    fn openapi_index_structural_invariants_hold() {
        let idx = load_index().expect("index loads");
        assert!(
            idx.operations.len() >= 400,
            "expected >= 400 ops, got {}",
            idx.operations.len()
        );

        let mut seen_ids = HashSet::new();
        for op in &idx.operations {
            assert!(
                seen_ids.insert(&op.operation_id),
                "duplicate operationId: {}",
                op.operation_id
            );

            // Every {param} in path must resolve to a declared path_param
            let declared: HashSet<&str> = op
                .path_params
                .iter()
                .filter_map(|p| p.get("name").and_then(Value::as_str))
                .collect();
            let mut rest = op.path.as_str();
            while let Some(start) = rest.find('{') {
                let after = &rest[start + 1..];
                let end = after.find('}').expect("closing brace");
                let pname = &after[..end];
                assert!(
                    declared.contains(pname),
                    "op '{}' path '{}' has undeclared param '{pname}'",
                    op.operation_id,
                    op.path
                );
                rest = &after[end + 1..];
            }
        }

        // Path-item parameters merged onto operations on /api/v1/schools/{school_id}/classes/{class_id}
        let update_class = idx
            .operations
            .iter()
            .find(|o| o.operation_id == "updateSchoolClass")
            .expect("updateSchoolClass");
        let pnames: Vec<&str> = update_class
            .path_params
            .iter()
            .filter_map(|p| p.get("name").and_then(Value::as_str))
            .collect();
        assert_eq!(pnames, vec!["school_id", "class_id"]);

        // header_params surfaced on handlePaymentWebhook
        let webhook = idx
            .operations
            .iter()
            .find(|o| o.operation_id == "handlePaymentWebhook")
            .expect("handlePaymentWebhook");
        assert!(
            webhook
                .header_params
                .iter()
                .any(|h| h.get("name").and_then(Value::as_str) == Some("X-Aya-Webhook-Signature"))
        );
    }

    #[test]
    fn describe_resolves_rfc6901_responses_preserves_31_type_arrays_and_handles_cycles_vs_siblings()
    {
        let idx = load_index().expect("index");
        let login_op = idx
            .operations
            .iter()
            .find(|o| o.operation_id == "login")
            .expect("login");
        let described = build_describe_output(idx, login_op);
        // #/components/responses/Unauthorized resolved
        assert!(described.responses["401"]["content"]["application/json"]["schema"].is_object());

        // OpenAPI 3.1 type array preserved (e.g. ["string", "null"] or ["integer", "null"])
        let serialized_idx = serde_json::to_string(&idx.components).expect("json");
        assert!(
            serialized_idx.contains(r#"["integer","null"]"#)
                || serialized_idx.contains(r#"["string","null"]"#)
        );

        // Sibling reuse vs true cycle guard
        let synth_root = json!({
            "components": {
                "schemas": {
                    "Shared": { "type": ["string", "null"] },
                    "Node": {
                        "type": "object",
                        "properties": {
                            "self_ref": { "$ref": "#/components/schemas/Node" },
                            "a": { "$ref": "#/components/schemas/Shared" },
                            "b": { "$ref": "#/components/schemas/Shared" }
                        }
                    }
                }
            }
        });
        let mut visited = HashSet::new();
        let resolved = resolve_refs(
            &synth_root,
            &json!({ "$ref": "#/components/schemas/Node" }),
            &mut visited,
            0,
        );
        assert_eq!(
            resolved["properties"]["self_ref"]["$circular"],
            "#/components/schemas/Node"
        );
        assert_eq!(
            resolved["properties"]["a"]["type"],
            json!(["string", "null"])
        );
        assert_eq!(
            resolved["properties"]["b"]["type"],
            json!(["string", "null"])
        );
        assert!(visited.is_empty());

        // RFC 6901 ~1 and ~0 unescaping
        let ptr_doc = json!({ "a/b": { "c~d": 42 } });
        assert_eq!(
            resolve_json_pointer(&ptr_doc, "#/a~1b/c~0d"),
            Some(&json!(42))
        );
    }

    #[test]
    fn call_guards_reject_plaintext_http_bad_params_bad_headers_and_multipart() {
        let idx = load_index().expect("index");

        // Plaintext http:// refused for bearer & login on non-loopback
        let mut login_http = base_call_args("login", "http://aya.example.org");
        login_http.dry_run = true;
        assert!(matches!(
            prepare_call(idx, &login_http),
            Err(ApiUsageError(_))
        ));

        // Loopback http:// allowed for login --dry-run
        let mut login_loopback = base_call_args("login", "http://127.0.0.1:8080/api/v1/");
        login_loopback.dry_run = true;
        login_loopback.body = Some(r#"{"email":"a@b.c","password":"x"}"#.to_string());
        let (prep, dry_val) = prepare_call(idx, &login_loopback).expect("loopback ok");
        assert_eq!(prep.url, "http://127.0.0.1:8080/api/v1/auth/login");
        assert_eq!(dry_val["dry_run"], true);

        // Bearer dry-run redacts Authorization without requiring env var
        let mut bearer_dry = base_call_args("updateSchoolClass", "https://aya.shamik.app/api/v1");
        bearer_dry.dry_run = true;
        bearer_dry.params = vec!["school_id=1".into(), "class_id=2=3".into()];
        let (prep_b, dry_b) = prepare_call(idx, &bearer_dry).expect("bearer dry ok");
        assert_eq!(
            prep_b.url,
            "https://aya.shamik.app/api/v1/schools/1/classes/2%3D3"
        );
        assert_eq!(dry_b["headers"]["Authorization"], "Bearer <redacted>");

        // Rejects '.', '..', empty path params
        for bad in [".", "..", ""] {
            let mut bad_p = bearer_dry.clone();
            bad_p.params = vec![format!("school_id={bad}"), "class_id=2".into()];
            assert!(matches!(prepare_call(idx, &bad_p), Err(ApiUsageError(_))));
        }

        // Rejects undeclared header and Authorization override
        let mut bad_h = bearer_dry.clone();
        bad_h.headers = vec!["X-Custom-Bad=1".into()];
        assert!(matches!(prepare_call(idx, &bad_h), Err(ApiUsageError(_))));

        let mut auth_h = bearer_dry.clone();
        auth_h.headers = vec!["Authorization=Bearer evil".into()];
        assert!(matches!(prepare_call(idx, &auth_h), Err(ApiUsageError(_))));

        // Allows declared header on handlePaymentWebhook
        let mut webhook = base_call_args("handlePaymentWebhook", "https://aya.shamik.app");
        webhook.dry_run = true;
        webhook.headers = vec!["x-aya-webhook-signature=sig123".into()];
        let (wh_prep, wh_dry) = prepare_call(idx, &webhook).expect("declared header ok");
        assert_eq!(wh_dry["headers"]["X-Aya-Webhook-Signature"], "<redacted>");
        assert!(
            wh_prep
                .headers
                .iter()
                .any(|(k, v)| k == "X-Aya-Webhook-Signature" && v == "sig123")
        );

        // Multipart-only op without --form gives actionable hint
        let mut mp = base_call_args("batchUploadDmsDocuments", "https://aya.shamik.app");
        mp.dry_run = true;
        let mp_err = prepare_call(idx, &mp).expect_err("multipart rejected without --form");
        assert!(mp_err.to_string().contains("--form"));

        // Multipart-only op with --form builds RFC 7578 body and redacts sensitive fields
        let tmp_upload =
            std::env::temp_dir().join(format!("aya-form-upload-{}.txt", std::process::id()));
        std::fs::write(&tmp_upload, b"hello aya").expect("write upload");
        mp.forms = vec![
            format!("file=@{}", tmp_upload.display()),
            "password=top_secret".to_string(),
        ];
        let (mp_prep, mp_dry) = prepare_call(idx, &mp).expect("multipart --form ok");
        assert!(
            mp_prep.headers.iter().any(
                |(k, v)| k == "Content-Type" && v.starts_with("multipart/form-data; boundary=")
            )
        );
        assert_eq!(mp_dry["body"]["password"], "<redacted>");
        assert_eq!(mp_dry["body"]["file"]["bytes"], 9);
        assert!(
            mp_prep
                .body_bytes
                .as_deref()
                .is_some_and(|b| b.windows(9).any(|w| w == b"hello aya"))
        );
        let _ = std::fs::remove_file(&tmp_upload);

        // Rejects SSRF target
        let mut ssrf = base_call_args("getHealth", "http://169.254.169.254");
        ssrf.dry_run = true;
        assert!(matches!(prepare_call(idx, &ssrf), Err(ApiUsageError(_))));

        // Validates @file body loading & 1 MiB cap
        let tmp_ok = std::env::temp_dir().join(format!("aya-body-ok-{}.json", std::process::id()));
        std::fs::write(&tmp_ok, br#"{"email":"a@b.c","password":"x"}"#).expect("write");
        let mut file_call = base_call_args("login", "https://aya.shamik.app");
        file_call.dry_run = true;
        file_call.body = Some(format!("@{}", tmp_ok.display()));
        let (file_prep, _) = prepare_call(idx, &file_call).expect("@file ok");
        assert!(file_prep.body_bytes.is_some());
        let _ = std::fs::remove_file(&tmp_ok);

        let tmp_big =
            std::env::temp_dir().join(format!("aya-body-big-{}.json", std::process::id()));
        let big_payload = format!("{{\"k\":\"{}\"}}", "a".repeat(MAX_BODY_BYTES + 16));
        std::fs::write(&tmp_big, big_payload.as_bytes()).expect("write big");
        file_call.body = Some(format!("@{}", tmp_big.display()));
        let big_err = prepare_call(idx, &file_call).expect_err("oversized @file must fail");
        assert!(big_err.to_string().contains("exceeds"));
        let _ = std::fs::remove_file(&tmp_big);
    }

    #[test]
    fn call_handles_204_304_binary_declined_html_preview_and_oversized_json() {
        let idx = load_index().expect("index");
        let listener = TcpListener::bind("127.0.0.1:0").expect("bind");
        let addr = listener.local_addr().expect("addr");

        let handle = thread::spawn(move || {
            for case_idx in 0..5 {
                if let Ok((mut stream, _)) = listener.accept() {
                    let mut buf = [0_u8; 1024];
                    let _ = stream.read(&mut buf);
                    let resp = match case_idx {
                        // 0: 304 Not Modified
                        0 => "HTTP/1.1 304 Not Modified\r\nConnection: close\r\n\r\n".to_string(),
                        // 1: 204 No Content
                        1 => "HTTP/1.1 204 No Content\r\nConnection: close\r\n\r\n".to_string(),
                        // 2: binary Content-Type declined before drain
                        2 => "HTTP/1.1 200 OK\r\nContent-Type: application/pdf; charset=binary\r\nContent-Length: 4096\r\nConnection: close\r\n\r\n%PDF-1.4".to_string(),
                        // 3: 200 text/html SPA fallback -> fail with 512-char preview
                        3 => {
                            let long_html = format!("<html>{}</html>", "x".repeat(600));
                            format!(
                                "HTTP/1.1 200 OK\r\nContent-Type: text/html; charset=utf-8\r\nContent-Length: {}\r\nConnection: close\r\n\r\n{}",
                                long_html.len(),
                                long_html
                            )
                        }
                        // 4: oversized JSON (> 1 MiB)
                        _ => {
                            let big = format!("{{\"data\":\"{}\"}}", "a".repeat(MAX_BODY_BYTES + 64));
                            format!(
                                "HTTP/1.1 200 OK\r\nContent-Type: application/json\r\nContent-Length: {}\r\nConnection: close\r\n\r\n{}",
                                big.len(),
                                big
                            )
                        }
                    };
                    let _ = stream.write_all(resp.as_bytes());
                }
            }
        });

        let base = format!("http://{addr}");

        // 0: 304
        let (p0, _) = prepare_call(idx, &base_call_args("getHealth", &base)).expect("prep");
        let (v0, c0) = execute_prepared(p0, 5, None, false);
        assert_eq!(c0, EXIT_OK);
        assert_eq!(v0["status"], 304);
        assert_eq!(v0["body"], Value::Null);

        // 1: 204
        let (p1, _) = prepare_call(idx, &base_call_args("getHealth", &base)).expect("prep");
        let (v1, c1) = execute_prepared(p1, 5, None, false);
        assert_eq!(c1, EXIT_OK);
        assert_eq!(v1["status"], 204);
        assert_eq!(v1["body"], Value::Null);

        // 2: binary declined (without --out)
        let (p2, _) = prepare_call(idx, &base_call_args("getHealth", &base)).expect("prep");
        let (v2, c2) = execute_prepared(p2, 5, None, false);
        assert_eq!(c2, EXIT_FAIL);
        assert_eq!(v2["binary_declined"], true);
        assert_eq!(v2["content_length"], 4096);

        // 3: 200 text/html SPA fallback truncated to 512 chars
        let (p3, _) = prepare_call(idx, &base_call_args("getHealth", &base)).expect("prep");
        let (v3, c3) = execute_prepared(p3, 5, None, false);
        assert_eq!(c3, EXIT_FAIL);
        assert_eq!(v3["ok"], false);
        let preview = v3["body_preview"].as_str().expect("preview");
        assert_eq!(preview.chars().count(), MAX_PREVIEW_CHARS);

        // 4: oversized JSON -> response_too_large exit 1
        let (p4, _) = prepare_call(idx, &base_call_args("getHealth", &base)).expect("prep");
        let (v4, c4) = execute_prepared(p4, 5, None, false);
        assert_eq!(c4, EXIT_FAIL);
        assert_eq!(v4["error"], "response_too_large");

        let _ = handle.join();
    }

    #[test]
    fn call_out_writes_binary_download_and_refuses_overwrite_without_force() {
        let idx = load_index().expect("index");
        let listener = TcpListener::bind("127.0.0.1:0").expect("bind");
        let addr = listener.local_addr().expect("addr");
        let handle = thread::spawn(move || {
            for _ in 0..3 {
                if let Ok((mut stream, _)) = listener.accept() {
                    let mut buf = [0_u8; 512];
                    let _ = stream.read(&mut buf);
                    let resp = "HTTP/1.1 200 OK\r\nContent-Type: application/pdf\r\nContent-Length: 8\r\nConnection: close\r\n\r\n%PDF-1.4";
                    let _ = stream.write_all(resp.as_bytes());
                }
            }
        });

        let base = format!("http://{addr}");
        let dest = std::env::temp_dir().join(format!("aya-dl-test-{}.pdf", std::process::id()));
        let _ = std::fs::remove_file(&dest);

        let (p, _) = prepare_call(idx, &base_call_args("getHealth", &base)).expect("prep");
        let (v, code) = execute_prepared(p, 5, Some(&dest), false);
        assert_eq!(code, EXIT_OK);
        assert_eq!(v["bytes_written"], 8);
        assert_eq!(std::fs::read(&dest).expect("read"), b"%PDF-1.4");

        // Refuses overwrite without --force
        let (p2, _) = prepare_call(idx, &base_call_args("getHealth", &base)).expect("prep");
        let (_, code2) = execute_prepared(p2, 5, Some(&dest), false);
        assert_eq!(code2, EXIT_FAIL);

        // Overwrites cleanly with --force
        let (p3, _) = prepare_call(idx, &base_call_args("getHealth", &base)).expect("prep");
        let (_, code3) = execute_prepared(p3, 5, Some(&dest), true);
        assert_eq!(code3, EXIT_OK);
        let _ = std::fs::remove_file(&dest);
        let _ = handle.join();
    }
}
