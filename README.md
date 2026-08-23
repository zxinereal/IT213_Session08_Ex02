# Bài 2 — Chunking tài liệu CRM

| Chiến lược | Loại A: quy trình hoàn tiền | Loại B: quy chế thân thiết |
|---|---|---|
| Token-based | Ưu: chunk gần đều, kiểm soát context window; hợp khi các bước dài/không có heading chuẩn. Nhược: có thể cắt giữa Bước 2 và điều kiện của nó. | Ưu: kích thước embedding ổn định. Nhược: dễ cắt ngang Điều/Chương, làm mất nghĩa pháp lý. |
| Header-based | Ưu: bảo toàn một nhóm bước dưới cùng heading. Nhược: heading không chuẩn hoặc section quá dài cần splitter thứ cấp. | Ưu: giữ nguyên Chương/Điều làm đơn vị nghĩa, metadata heading hỗ trợ truy vết. Nhược: section dài tạo chunk không đều, có thể vượt context. |

## Lựa chọn cấu hình

Loại A dùng `TokenTextSplitter(600, 120, 5, 10000, true)`: `keepSeparator=true` giữ dấu phân cách; phần dư dưới 120 ký tự nhập vào chunk trước, ngăn một bước/ghi chú ngắn mất điều kiện đi kèm. Trong triển khai production, nên đưa heading `# Quy trình hoàn tiền` vào đầu mỗi chunk hoặc dùng overlap nếu quy trình thường xuyên tham chiếu bước trước.

Loại B dùng `HeaderBasedMarkdownTextSplitter` (một `TextSplitter` nhỏ trong project): ranh giới heading là ranh giới ngữ nghĩa. Spring AI 1.0 chỉ có `TokenTextSplitter` built-in; lớp này hiện thực chiến lược header-based mà đề bài yêu cầu. Nếu một Điều quá dài, áp dụng token splitter thứ hai *bên trong Điều đó*, đồng thời copy heading vào metadata/chunk để bảo vệ ngữ cảnh.

`minChunkSizeChars` không phải overlap: nó quyết định khi nào phần đuôi quá ngắn sẽ được gộp vào chunk trước. Ngưỡng này tránh vector “mồ côi”; quá lớn lại ghép các ý không liên quan. Vì vậy phải đo retrieval trên câu hỏi CRM có nhãn trước khi điều chỉnh.

## Log kỳ vọng khi Spring tạo beans

```text
INFO CrmTextSplitterConfiguration : TEXT_SPLITTER_REGISTERED name=refundTokenTextSplitter strategy=token chunkSize=600 minChunkSizeChars=120
INFO CrmTextSplitterConfiguration : TEXT_SPLITTER_REGISTERED name=loyaltyHeaderTextSplitter strategy=markdown-header
```
