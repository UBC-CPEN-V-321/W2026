// Only the upstream Responses HTTP call is replaced. Device requests still pass through
// authentication, file validation, the production extractor and its error mapping.
function completed(result) {
  return Response.json({ status: 'completed', output: [{ type: 'message', content: [
    { type: 'output_text', text: JSON.stringify(result) }
  ] }] });
}

// UC-02 fixtures use simple, unquoted rows. Reflect the uploaded test values through
// the Responses wire format so file selection, validation and review run in the app.
function statementResponse(csv) {
  const [header, ...rows] = csv.trimEnd().split(/\r?\n/);
  if (header !== 'date,merchant,amount,currency,category,kind,notes') return new Response(null, { status: 400 });
  const transactions = rows.map(row => {
    const [date, merchant, amount, currency, category, kind, notes] = row.split(',');
    return { date, merchant, amount, currency, category, kind, notes, warnings: [] };
  });
  return completed({ transactions, receipt: null, warnings: [] });
}

/** @param {import('express').Express} app */
module.exports = function receiptRecognition(app) {
  const calls = new Map();
  app.get('/test/receipt-calls/:name', (req, res) => { res.json({ count: calls.get(req.params.name) || 0 }); });
  return (_url, options) => {
    const body = options.body;
    if (typeof body !== 'string') return new Response(null, { status: 400 });
    const [, file] = JSON.parse(body).input[0].content;
    if (file?.type === 'input_text' && typeof file.text === 'string') return statementResponse(file.text);
    const name = file?.filename;
    if (typeof name !== 'string' || !/^uc01-(success|retry|group|size)-[a-f0-9]{8}\.pdf$/.test(name) ||
        !file.file_data.startsWith('data:application/pdf;base64,')) return new Response(null, { status: 400 });
    const count = (calls.get(name) || 0) + 1;
    calls.set(name, count);
    if (name.startsWith('uc01-retry-') && count === 1) return new Response(null, { status: 503 });
    return completed({
      transactions: [{ kind: 'expense', amount: '24.00', currency: 'CAD', date: '2026-01-15',
        merchant: name.slice(0, -4), category: 'Food', notes: '', warnings: [] }],
      receipt: { subtotal: '20.00', tax: '1.00', tip: '3.00',
        items: [{ name: 'Pasta', quantity: '2', unitPrice: '10.00' }] }, warnings: []
    });
  };
};
