import 'dart:typed_data';

import 'package:file_picker/file_picker.dart';

final class PickedFileData {
  const PickedFileData({required this.filename, required this.bytes});

  final String filename;
  final Uint8List bytes;
}

abstract interface class FilePickerAdapter {
  Future<PickedFileData?> pickDocument({List<String>? allowedExtensions});

  Future<List<PickedFileData>> pickMultipleDocuments({
    List<String>? allowedExtensions,
  });
}

final class PlatformFilePickerAdapter implements FilePickerAdapter {
  const PlatformFilePickerAdapter();

  static const List<String> defaultExtensions = <String>[
    'pdf',
    'png',
    'jpg',
    'jpeg',
    'webp',
    'txt',
    'csv',
    'docx',
    'xlsx',
  ];

  @override
  Future<PickedFileData?> pickDocument({
    List<String>? allowedExtensions,
  }) async {
    final picked = await FilePicker.pickFile(
      type: FileType.custom,
      allowedExtensions: allowedExtensions ?? defaultExtensions,
    );
    if (picked == null) return null;
    final bytes = await picked.readAsBytes();
    return PickedFileData(filename: picked.name, bytes: bytes);
  }

  @override
  Future<List<PickedFileData>> pickMultipleDocuments({
    List<String>? allowedExtensions,
  }) async {
    final pickedList = await FilePicker.pickFiles(
      type: FileType.custom,
      allowedExtensions: allowedExtensions ?? defaultExtensions,
    );
    if (pickedList.isEmpty) return const <PickedFileData>[];
    final results = <PickedFileData>[];
    for (final picked in pickedList) {
      final bytes = await picked.readAsBytes();
      results.add(PickedFileData(filename: picked.name, bytes: bytes));
    }
    return results;
  }
}

final class MemoryFilePickerAdapter implements FilePickerAdapter {
  MemoryFilePickerAdapter({this.nextFile, this.nextFiles});

  PickedFileData? nextFile;
  List<PickedFileData>? nextFiles;
  int pickCount = 0;
  int multiPickCount = 0;

  @override
  Future<PickedFileData?> pickDocument({
    List<String>? allowedExtensions,
  }) async {
    pickCount += 1;
    if (nextFile != null) return nextFile;
    if (nextFiles != null && nextFiles!.isNotEmpty) return nextFiles!.first;
    return null;
  }

  @override
  Future<List<PickedFileData>> pickMultipleDocuments({
    List<String>? allowedExtensions,
  }) async {
    multiPickCount += 1;
    if (nextFiles != null && nextFiles!.isNotEmpty) {
      return List<PickedFileData>.unmodifiable(nextFiles!);
    }
    if (nextFile != null) {
      return <PickedFileData>[nextFile!];
    }
    return const <PickedFileData>[];
  }
}
