import 'dart:typed_data';

import 'package:file_picker/file_picker.dart';

abstract interface class FileDownloadAdapter {
  Future<bool> saveBytes({
    required String filename,
    required Uint8List bytes,
    String mimeType = 'application/octet-stream',
  });
}

final class PlatformFileDownloadAdapter implements FileDownloadAdapter {
  const PlatformFileDownloadAdapter();

  @override
  Future<bool> saveBytes({
    required String filename,
    required Uint8List bytes,
    String mimeType = 'application/octet-stream',
  }) async {
    final savedUri = await FilePicker.saveFile(
      fileName: filename,
      bytes: bytes,
      mimeType: mimeType,
    );
    return savedUri != null;
  }
}

final class MemoryFileDownloadAdapter implements FileDownloadAdapter {
  final List<String> savedFilenames = <String>[];

  @override
  Future<bool> saveBytes({
    required String filename,
    required Uint8List bytes,
    String mimeType = 'application/octet-stream',
  }) async {
    savedFilenames.add(filename);
    return true;
  }
}
