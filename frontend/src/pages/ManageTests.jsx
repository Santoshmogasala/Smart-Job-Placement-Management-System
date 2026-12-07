import { useEffect, useState } from 'react';
import { testApi, errorMessage } from '../services/api';
import { Alert } from '../components/ui';

const CATEGORIES = ['Quantitative', 'Logical Reasoning', 'Verbal', 'Java', 'SQL'];
const blankQ = { questionText: '', optionA: '', optionB: '', optionC: '', optionD: '', correctOption: 'A', category: 'Quantitative', difficulty: 'EASY' };

export default function ManageTests() {
  const [questions, setQuestions] = useState([]);
  const [tests, setTests] = useState([]);
  const [q, setQ] = useState(blankQ);
  const [selected, setSelected] = useState({});
  const [testForm, setTestForm] = useState({ title: '', description: '', durationMinutes: 30 });
  const [msg, setMsg] = useState({ type: '', text: '' });

  const load = () => {
    testApi.questions().then(setQuestions).catch((e) => setMsg({ type: 'error', text: errorMessage(e) }));
    testApi.list().then(setTests).catch(() => {});
  };
  useEffect(() => { load(); }, []);

  const addQuestion = async (e) => {
    e.preventDefault();
    try { await testApi.createQuestion(q); setQ(blankQ); setMsg({ type: 'success', text: 'Question added' }); load(); }
    catch (err) { setMsg({ type: 'error', text: errorMessage(err) }); }
  };

  const removeQuestion = async (id) => {
    try { await testApi.deleteQuestion(id); load(); } catch (err) { setMsg({ type: 'error', text: errorMessage(err) }); }
  };

  const createTest = async (e) => {
    e.preventDefault();
    const refs = Object.keys(selected).filter((id) => selected[id]).map((id) => ({ questionId: Number(id), marks: 1 }));
    if (!refs.length) return setMsg({ type: 'error', text: 'Select at least one question' });
    try {
      await testApi.create({ ...testForm, durationMinutes: Number(testForm.durationMinutes), active: true, questions: refs });
      setSelected({}); setTestForm({ title: '', description: '', durationMinutes: 30 });
      setMsg({ type: 'success', text: 'Test created' }); load();
    } catch (err) { setMsg({ type: 'error', text: errorMessage(err) }); }
  };

  const setF = (k) => (e) => setQ({ ...q, [k]: e.target.value });

  return (
    <div>
      <h2>Questions &amp; Tests</h2>
      <Alert type={msg.type}>{msg.text}</Alert>

      <form className="card" onSubmit={addQuestion}>
        <h3>Add Question</h3>
        <label>Question<textarea required rows="2" value={q.questionText} onChange={setF('questionText')} /></label>
        <div className="grid-2">
          {['A', 'B', 'C', 'D'].map((o) => <label key={o}>Option {o}<input required value={q['option' + o]} onChange={setF('option' + o)} /></label>)}
          <label>Correct answer<select value={q.correctOption} onChange={setF('correctOption')}>{['A', 'B', 'C', 'D'].map((o) => <option key={o}>{o}</option>)}</select></label>
          <label>Category<select value={q.category} onChange={setF('category')}>{CATEGORIES.map((c) => <option key={c}>{c}</option>)}</select></label>
          <label>Difficulty<select value={q.difficulty} onChange={setF('difficulty')}><option>EASY</option><option>MEDIUM</option><option>HARD</option></select></label>
        </div>
        <button className="btn">Add Question</button>
      </form>

      <form className="card" onSubmit={createTest}>
        <h3>Create Test</h3>
        <div className="grid-2">
          <label>Title<input required value={testForm.title} onChange={(e) => setTestForm({ ...testForm, title: e.target.value })} /></label>
          <label>Duration (minutes)<input type="number" min="1" required value={testForm.durationMinutes} onChange={(e) => setTestForm({ ...testForm, durationMinutes: e.target.value })} /></label>
        </div>
        <label>Description<input value={testForm.description} onChange={(e) => setTestForm({ ...testForm, description: e.target.value })} /></label>
        <p className="muted">Select questions to include:</p>
        <div className="q-list">
          {questions.map((x) => (
            <div key={x.id} className="q-item">
              <label><input type="checkbox" checked={!!selected[x.id]} onChange={(e) => setSelected({ ...selected, [x.id]: e.target.checked })} />
                <b>[{x.category}]</b> {x.questionText} <small className="muted">(answer: {x.correctOption})</small></label>
              <button type="button" className="btn btn-outline btn-sm" onClick={() => removeQuestion(x.id)}>Delete</button>
            </div>
          ))}
        </div>
        <button className="btn">Create Test</button>
      </form>

      <h3>Existing Tests</h3>
      <table className="table">
        <thead><tr><th>Title</th><th>Duration</th><th>Questions</th><th>Marks</th></tr></thead>
        <tbody>{tests.map((t) => <tr key={t.id}><td>{t.title}</td><td>{t.durationMinutes} min</td><td>{t.questionCount}</td><td>{t.totalMarks}</td></tr>)}</tbody>
      </table>
    </div>
  );
}
