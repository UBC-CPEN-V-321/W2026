// Only the upstream Responses HTTP call is replaced. Device requests still pass through
// authentication, file validation, the production extractor and its error mapping.
module.exports = function receiptRecognition(app) {
  const calls = new Map();
  app.get('/test/receipt-calls/:name', (req, res) => res.json({ count: calls.get(req.params.name) || 0 }));
  return async (_url, options) => {
    const file = JSON.parse(options.body).input[0].content.find(part => part.type === 'input_file');
    const name = file?.filename;
    if (!/^uc01-(success|retry|group|size)-[a-f0-9]{8}\.pdf$/.test(name) ||
        !file.file_data.startsWith('data:application/pdf;base64,')) return new Response(null, { status: 400 });
    const count = (calls.get(name) || 0) + 1;
    calls.set(name, count);
    if (name.startsWith('uc01-retry-') && count === 1) return new Response(null, { status: 503 });
    const text = JSON.stringify({
      transactions: [{ kind: 'expense', amount: '24.00', currency: 'CAD', date: '2026-01-15',
        merchant: name.slice(0, -4), category: 'Food', notes: '', warnings: [] }],
      receipt: { subtotal: '20.00', tax: '1.00', tip: '3.00',
        items: [{ name: 'Pasta', quantity: '2', unitPrice: '10.00' }] }, warnings: []
    });
    return Response.json({ status: 'completed', output: [{ type: 'message', content: [{ type: 'output_text', text }] }] });
  };
};
