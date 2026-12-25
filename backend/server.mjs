import express from 'express';
import helmet from 'helmet';
import rateLimit from 'express-rate-limit';

const app = express();
app.disable('x-powered-by');
app.use(helmet());
app.use(express.json({ limit: '16kb' }));
app.use(rateLimit({ windowMs: 60_000, limit: 20, standardHeaders: 'draft-8', legacyHeaders: false }));

const apiKey = process.env.OPENAI_API_KEY;
const model = process.env.OPENAI_MODEL || 'gpt-6.3-astra';
const port = Number(process.env.PORT || 8080);

app.get('/health', (_req, res) => {
  res.json({ status: 'ok', providerConfigured: Boolean(apiKey), model: apiKey ? model : null });
});

app.post('/chat', async (req, res) => {
  try {
    if (!apiKey) return res.status(503).json({ error: 'AI provider is not configured on the server.' });
    const message = typeof req.body?.message === 'string' ? req.body.message.trim() : '';
    if (!message) return res.status(400).json({ error: 'Message is required.' });
    if (message.length > 6000) return res.status(413).json({ error: 'Message is too long.' });

    const response = await fetch('https://api.openai.com/v1/responses', {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${apiKey}`,
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        model,
        store: false,
        instructions: [
          'You are JARVIS, the conversational assistant inside JARVIS FIRST STEPS.',
          'Be clear, calm, accurate, and concise. Do not claim to have performed actions inside the Android app.',
          'If a request requires changing app data, explain that this build can answer conversationally but must use the app command/action flow to make changes.',
          'Do not claim access to the user’s phone, files, timetable, tasks, gym, or study records unless that information is explicitly included in this request.',
          'Ask a concise clarification question when needed. Be transparent about uncertainty.'
        ].join(' '),
        input: message,
        max_output_tokens: 700
      })
    });
    const data = await response.json().catch(() => ({}));
    if (!response.ok) {
      const detail = data?.error?.message || `Provider returned HTTP ${response.status}`;
      return res.status(502).json({ error: detail });
    }
    const reply = (data.output || [])
      .filter(item => item.type === 'message')
      .flatMap(item => item.content || [])
      .filter(part => part.type === 'output_text')
      .map(part => part.text || '')
      .join('\n').trim();
    if (!reply) return res.status(502).json({ error: 'The AI provider returned no text.' });
    res.json({ reply, model, provider: 'openai' });
  } catch (error) {
    console.error('chat request failed:', error?.message || error);
    res.status(500).json({ error: 'The AI service could not complete the request.' });
  }
});

app.listen(port, '0.0.0.0', () => {
  console.log(`JARVIS AI backend listening on port ${port}`);
});
