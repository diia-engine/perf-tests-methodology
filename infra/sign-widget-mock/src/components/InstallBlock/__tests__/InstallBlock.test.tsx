import React from 'react';
import { shallow } from 'enzyme';

import InstallBlock from '../InstallBlock';


describe('InstallBlock', () => {
  it('should render div with correct id', () => {
    const wrapper = shallow(<InstallBlock />);
    expect(wrapper.find('#installBlock').exists()).toBeTruthy();
  });
  it('should call window.location.reload when link clicked', () => {
    const fn = jest.fn();
    jest.spyOn(window as any, 'location', 'get').mockImplementation(() => ({ reload: fn }) as any);
    const wrapper = shallow(<InstallBlock />);
    wrapper.find('[title="Оновити сторінку"]').simulate('click');
    expect(fn).toHaveBeenCalledWith();
  });
});
