use std::collections::BTreeMap;
use std::env;
use std::fs;
use std::path::Path;

use saphyr::{LoadableYamlNode, Scalar, Yaml};
use serde_json::{Map, Number, Value};

const HTTP_METHODS: &[&str] = &["get", "post", "put", "patch", "delete", "options", "head"];

fn main() -> Result<(), Box<dyn std::error::Error>> {
    let manifest_dir = env::var("CARGO_MANIFEST_DIR")?;
    let spec_path = Path::new(&manifest_dir).join("../../spec/openapi/aya-v1.yaml");
    println!("cargo:rerun-if-changed=../../spec/openapi/aya-v1.yaml");

    let raw = fs::read_to_string(&spec_path)?;
    // Compact 8-hex FNV-1a fingerprint so `aya --version` surfaces spec skew with zero extra deps.
    let mut hash: u64 = 0xcbf2_9ce4_8422_2325;
    for byte in raw.as_bytes() {
        hash ^= u64::from(*byte);
        hash = hash.wrapping_mul(0x0100_0000_01b3);
    }
    let spec_hash = format!("{:08x}", (hash >> 32) ^ (hash & 0xffff_ffff));
    let docs = Yaml::load_from_str(&raw)?;
    let root_yaml = docs
        .first()
        .ok_or("spec/openapi/aya-v1.yaml contained no YAML documents")?;
    let root = yaml_to_json(root_yaml)?;

    let openapi = root
        .get("openapi")
        .and_then(Value::as_str)
        .unwrap_or("3.1.0")
        .to_string();
    let title = root
        .get("info")
        .and_then(|i| i.get("title"))
        .and_then(Value::as_str)
        .unwrap_or("Aya API")
        .to_string();
    let version = root
        .get("info")
        .and_then(|i| i.get("version"))
        .and_then(Value::as_str)
        .unwrap_or("0.0.0")
        .to_string();
    let default_security = root
        .get("security")
        .cloned()
        .unwrap_or_else(|| Value::Array(Vec::new()));
    let default_is_public = matches!(&default_security, Value::Array(arr) if arr.is_empty());

    let components = root
        .get("components")
        .cloned()
        .unwrap_or_else(|| Value::Object(Map::new()));

    let mut operations = Vec::new();
    if let Some(paths_map) = root.get("paths").and_then(Value::as_object) {
        for (path_str, path_item) in paths_map {
            let Some(path_obj) = path_item.as_object() else {
                continue;
            };
            let path_level_params = path_obj
                .get("parameters")
                .and_then(Value::as_array)
                .cloned()
                .unwrap_or_default();

            for &method_lc in HTTP_METHODS {
                let Some(op_val) = path_obj.get(method_lc) else {
                    continue;
                };
                let Some(op_obj) = op_val.as_object() else {
                    continue;
                };

                let operation_id = op_obj
                    .get("operationId")
                    .and_then(Value::as_str)
                    .unwrap_or("")
                    .to_string();
                if operation_id.is_empty() {
                    continue;
                }

                let tags: Vec<String> = op_obj
                    .get("tags")
                    .and_then(Value::as_array)
                    .map(|arr| {
                        arr.iter()
                            .filter_map(Value::as_str)
                            .map(ToString::to_string)
                            .collect()
                    })
                    .unwrap_or_default();
                let summary = op_obj
                    .get("summary")
                    .and_then(Value::as_str)
                    .unwrap_or("")
                    .to_string();

                let auth = match op_obj.get("security") {
                    Some(Value::Array(arr)) if arr.is_empty() => "public",
                    Some(Value::Array(_)) => "bearer",
                    _ if default_is_public => "public",
                    _ => "bearer",
                };

                let op_params = op_obj
                    .get("parameters")
                    .and_then(Value::as_array)
                    .cloned()
                    .unwrap_or_default();
                let merged_params = merge_parameters(&path_level_params, &op_params);

                let mut path_params = Vec::new();
                let mut query_params = Vec::new();
                let mut header_params = Vec::new();
                for param in merged_params {
                    match param.get("in").and_then(Value::as_str) {
                        Some("path") => path_params.push(param),
                        Some("query") => query_params.push(param),
                        Some("header") => header_params.push(param),
                        _ => {}
                    }
                }

                let request_body = op_obj.get("requestBody").map(normalize_request_body);
                let responses = op_obj
                    .get("responses")
                    .cloned()
                    .unwrap_or_else(|| Value::Object(Map::new()));

                let mut op_out = Map::new();
                op_out.insert("operation_id".to_string(), Value::String(operation_id));
                op_out.insert(
                    "method".to_string(),
                    Value::String(method_lc.to_ascii_uppercase()),
                );
                op_out.insert("path".to_string(), Value::String(path_str.clone()));
                op_out.insert(
                    "tags".to_string(),
                    Value::Array(tags.into_iter().map(Value::String).collect()),
                );
                op_out.insert("summary".to_string(), Value::String(summary));
                op_out.insert("auth".to_string(), Value::String(auth.to_string()));
                op_out.insert("path_params".to_string(), Value::Array(path_params));
                op_out.insert("query_params".to_string(), Value::Array(query_params));
                op_out.insert("header_params".to_string(), Value::Array(header_params));
                op_out.insert(
                    "request_body".to_string(),
                    request_body.unwrap_or(Value::Null),
                );
                op_out.insert("responses".to_string(), responses);

                operations.push(Value::Object(op_out));
            }
        }
    }

    println!("cargo:rustc-env=AYA_SPEC_VERSION={version}");
    println!("cargo:rustc-env=AYA_SPEC_HASH={spec_hash}");

    let mut index = Map::new();
    index.insert("openapi".to_string(), Value::String(openapi));
    index.insert("title".to_string(), Value::String(title));
    index.insert("version".to_string(), Value::String(version));
    index.insert("default_security".to_string(), default_security);
    index.insert("components".to_string(), components);
    index.insert("operations".to_string(), Value::Array(operations));

    let out_dir = env::var("OUT_DIR")?;
    let out_path = Path::new(&out_dir).join("openapi-index.json");
    let encoded = serde_json::to_vec(&Value::Object(index))?;
    fs::write(out_path, encoded)?;

    Ok(())
}

fn merge_parameters(path_params: &[Value], op_params: &[Value]) -> Vec<Value> {
    // Preserve deterministic order while letting operation-level parameters
    // override path-item-level parameters keyed by (name, in).
    let mut order: Vec<(String, String)> = Vec::new();
    let mut map: BTreeMap<(String, String), Value> = BTreeMap::new();

    for param in path_params.iter().chain(op_params.iter()) {
        let name = param
            .get("name")
            .and_then(Value::as_str)
            .unwrap_or("")
            .to_string();
        let location = param
            .get("in")
            .and_then(Value::as_str)
            .unwrap_or("")
            .to_string();
        if name.is_empty() && location.is_empty() {
            continue;
        }
        let key = (name, location);
        if !map.contains_key(&key) {
            order.push(key.clone());
        }
        map.insert(key, param.clone());
    }

    order.into_iter().filter_map(|k| map.remove(&k)).collect()
}

fn normalize_request_body(raw: &Value) -> Value {
    let required = raw
        .get("required")
        .and_then(Value::as_bool)
        .unwrap_or(false);
    let content = raw
        .get("content")
        .cloned()
        .unwrap_or_else(|| Value::Object(Map::new()));
    let content_types: Vec<Value> = content
        .as_object()
        .map(|obj| obj.keys().cloned().map(Value::String).collect())
        .unwrap_or_default();

    let mut out = Map::new();
    out.insert("required".to_string(), Value::Bool(required));
    out.insert("content_types".to_string(), Value::Array(content_types));
    out.insert("content".to_string(), content);
    Value::Object(out)
}

fn yaml_to_json(node: &Yaml<'_>) -> Result<Value, String> {
    match node {
        Yaml::Value(scalar) => Ok(scalar_to_json(scalar)),
        Yaml::Representation(raw, style, tag) => {
            let scalar = Scalar::parse_from_cow_and_metadata(raw.clone(), *style, tag.as_ref())
                .ok_or_else(|| format!("failed to parse YAML scalar: {raw}"))?;
            Ok(scalar_to_json(&scalar))
        }
        Yaml::Sequence(seq) => {
            let mut arr = Vec::with_capacity(seq.len());
            for item in seq {
                arr.push(yaml_to_json(item)?);
            }
            Ok(Value::Array(arr))
        }
        Yaml::Mapping(mapping) => {
            let mut map = Map::with_capacity(mapping.len());
            for (k, v) in mapping {
                let key_str = yaml_key_to_string(k)?;
                map.insert(key_str, yaml_to_json(v)?);
            }
            Ok(Value::Object(map))
        }
        Yaml::Tagged(_, inner) => yaml_to_json(inner),
        Yaml::Alias(_) => Err("unsupported YAML alias in OpenAPI spec".to_string()),
        Yaml::BadValue => Err("invalid YAML node in OpenAPI spec".to_string()),
    }
}

fn scalar_to_json(scalar: &Scalar<'_>) -> Value {
    match scalar {
        Scalar::Null => Value::Null,
        Scalar::Boolean(b) => Value::Bool(*b),
        Scalar::Integer(i) => Value::Number(Number::from(*i)),
        Scalar::FloatingPoint(f) => Number::from_f64(f.into_inner())
            .map(Value::Number)
            .unwrap_or(Value::Null),
        Scalar::String(s) => Value::String(s.to_string()),
    }
}

fn yaml_key_to_string(node: &Yaml<'_>) -> Result<String, String> {
    match node {
        Yaml::Value(Scalar::String(s)) => Ok(s.to_string()),
        Yaml::Value(Scalar::Integer(i)) => Ok(i.to_string()),
        Yaml::Value(Scalar::Boolean(b)) => Ok(b.to_string()),
        Yaml::Representation(s, _, _) => Ok(s.to_string()),
        Yaml::Tagged(_, inner) => yaml_key_to_string(inner),
        other => Err(format!("non-scalar YAML mapping key: {other:?}")),
    }
}
